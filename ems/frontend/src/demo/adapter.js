/**
 * The demo build's stand-in for the Spring Boot backend, plugged into axios as an adapter.
 *
 * Used only when VITE_DEMO=true, so the app can be tried from a plain web page. It follows
 * the same rules as the services in backend/, but keeps everything in this browser tab.
 */
import { AxiosError } from 'axios';

const KEY = 'ems-demo-v1';
const PASSWORD = 'demo1234';
let state;

const pad = (n) => String(n).padStart(2, '0');
const day = (offset) => {
  const d = new Date();
  d.setDate(d.getDate() + offset);
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;
};
const daysIn = (r) => Math.round((Date.parse(r.endDate) - Date.parse(r.startDate)) / 86400000) + 1;

function sample() {
  const people = [
    [1, 'Anita Rao', 'admin@ems.demo', 'Administration', 'HR Lead', 'ADMIN', null, 20],
    [2, 'Vikram Shah', 'manager@ems.demo', 'Engineering', 'Engineering Manager', 'MANAGER', 1, 18],
    [3, 'Priya Nair', 'employee@ems.demo', 'Engineering', 'Software Developer', 'EMPLOYEE', 2, 17],
    [4, 'Rohan Das', 'rohan@ems.demo', 'Engineering', 'QA Engineer', 'EMPLOYEE', 2, 20],
    [5, 'Meera Iyer', 'meera@ems.demo', 'Finance', 'Accountant', 'EMPLOYEE', 1, 15],
  ].map(([id, fullName, email, department, designation, role, managerId, annualLeaveBalance]) => (
    { id, fullName, email, department, designation, role, managerId, annualLeaveBalance, password: PASSWORD }));
  const leave = [
    [1, 3, day(-24), day(-22), 'Family wedding', 'APPROVED'],
    [2, 3, day(12), day(13), 'Trip home', 'PENDING'],
    [3, 4, day(6), day(6), 'Doctor appointment', 'PENDING'],
    [4, 5, day(20), day(24), 'Holiday', 'PENDING'],
    [5, 2, day(-40), day(-39), 'Moving house', 'APPROVED'],
  ].map(([id, employeeId, startDate, endDate, reason, status]) => ({ id, employeeId, startDate, endDate, reason, status }));
  const attendance = [2, 3, 4].flatMap((employeeId) => [-3, -2, -1].map((offset, i) => ({
    id: employeeId * 10 + i, employeeId, date: day(offset),
    checkInTime: `${day(offset)}T09:0${employeeId + i}:00`, checkOutTime: `${day(offset)}T18:1${i}:00`,
  })));
  return { people, leave, attendance, nextId: 100 };
}

function load() {
  if (state) return;
  try {
    state = JSON.parse(sessionStorage.getItem(KEY));
  } catch {
    // Storage can be blocked. The demo then lasts until the page is reloaded.
  }
  state ??= sample();
}

export function resetDemo() {
  state = undefined;
  try {
    sessionStorage.removeItem(KEY);
    localStorage.removeItem('ems_token');
    localStorage.removeItem('ems_user');
  } catch {
    // Nothing was saved, so there is nothing to clear.
  }
}

class Refused extends Error {
  constructor(status, message) {
    super(message);
    this.status = status;
  }
}
const refuse = (status, message) => { throw new Refused(status, message); };

export async function demoAdapter(config) {
  await new Promise((done) => setTimeout(done, 120)); // long enough to see the button react
  load();
  const body = typeof config.data === 'string' ? JSON.parse(config.data) : config.data ?? {};
  const token = String(config.headers?.Authorization ?? '').replace('Bearer demo-', '');
  let status = 200;
  let data;
  try {
    data = handle(config.method.toUpperCase(), config.url.split('/').filter(Boolean), body, state.people.find((p) => String(p.id) === token));
  } catch (error) {
    if (!(error instanceof Refused)) throw error;
    status = error.status;
    data = { error: error.message };
  }
  try {
    sessionStorage.setItem(KEY, JSON.stringify(state));
  } catch {
    // See load(): the demo still works without storage.
  }
  const response = { data: data === undefined ? '' : structuredClone(data), status, statusText: '', headers: {}, config };
  if (status >= 400) throw new AxiosError(data.error, AxiosError.ERR_BAD_REQUEST, config, null, response);
  return response;
}

function handle(method, [area, a, b], body, me) {
  const person = (id) => state.people.find((p) => p.id === Number(id));
  const session = (p) => ({ token: `demo-${p.id}`, email: p.email, role: p.role, employeeId: p.id, fullName: p.fullName });

  if (area === 'auth' && a === 'login') {
    const found = state.people.find((p) => p.email === body.email && p.password === body.password);
    return found ? session(found) : refuse(401, 'Invalid credentials');
  }
  if (area === 'auth' && a === 'register') {
    if (state.people.some((p) => p.email === body.email)) refuse(409, 'An account with this email already exists');
    // Reports to the sample manager, so a new visitor can try the approval from the other side.
    const added = { ...body, id: state.nextId++, role: 'EMPLOYEE', managerId: 2, annualLeaveBalance: 20 };
    state.people.push(added);
    return session(added);
  }

  if (!me) refuse(401, 'Not signed in');
  const isAdmin = me.role === 'ADMIN';
  const isReviewer = isAdmin || me.role === 'MANAGER';
  const mayAccess = (id) => {
    const isTheirManager = me.role === 'MANAGER' && person(id)?.managerId === me.id;
    if (!isAdmin && me.id !== Number(id) && !isTheirManager) refuse(403, "You can only access your own or your team's records");
  };
  const ref = (id) => ({ id: Number(id), fullName: person(id)?.fullName ?? null });
  const showLeave = (r) => ({ ...r, employee: ref(r.employeeId) });

  if (area === 'employees') {
    if (!isReviewer || (method !== 'GET' && !isAdmin)) refuse(403, "You don't have permission to do this");
    if (method === 'DELETE') {
      if (me.id === Number(a)) refuse(400, 'You are signed in as this person');
      state.people = state.people.filter((p) => p.id !== Number(a));
      state.people.forEach((p) => { if (p.managerId === Number(a)) p.managerId = null; });
      state.leave = state.leave.filter((r) => r.employeeId !== Number(a));
      state.attendance = state.attendance.filter((r) => r.employeeId !== Number(a));
      return undefined;
    }
    return state.people.map(({ password, ...p }) => ({ ...p, managerName: person(p.managerId)?.fullName ?? null }));
  }

  if (area === 'leave') {
    const pending = state.leave.filter((r) => r.status === 'PENDING');
    if (a === 'apply') {
      mayAccess(b);
      if (body.endDate < body.startDate) refuse(400, 'End date cannot be before start date');
      const balance = person(b).annualLeaveBalance;
      if (daysIn(body) > balance) refuse(400, `Requested ${daysIn(body)} days but only ${balance} remaining`);
      const added = { id: state.nextId++, employeeId: Number(b), startDate: body.startDate, endDate: body.endDate, reason: body.reason, status: 'PENDING' };
      state.leave.push(added);
      return showLeave(added);
    }
    if (a === 'employee') {
      mayAccess(b);
      return state.leave.filter((r) => r.employeeId === Number(b)).map(showLeave);
    }
    if (!isReviewer) refuse(403, "You don't have permission to do this");
    if (a === 'pending') return pending.map(showLeave);
    if (a === 'manager') return pending.filter((r) => person(r.employeeId)?.managerId === Number(b)).map(showLeave);

    const request = state.leave.find((r) => r.id === Number(a)) ?? refuse(404, 'Leave request not found');
    if (request.status !== 'PENDING') refuse(400, `This request has already been ${request.status}`);
    const applicant = person(request.employeeId);
    if (!isAdmin && applicant.managerId !== me.id) refuse(403, "You can only review your own team's requests");
    if (b === 'approve') {
      if (daysIn(request) > applicant.annualLeaveBalance) refuse(400, 'Employee no longer has enough leave balance');
      applicant.annualLeaveBalance -= daysIn(request);
    }
    request.status = b === 'approve' ? 'APPROVED' : 'REJECTED';
    return showLeave(request);
  }

  if (area === 'attendance') {
    mayAccess(a);
    const mine = state.attendance.filter((r) => r.employeeId === Number(a));
    if (b === 'history') return mine;
    const now = new Date();
    const time = `${day(0)}T${pad(now.getHours())}:${pad(now.getMinutes())}:${pad(now.getSeconds())}`;
    const today = mine.find((r) => r.date === day(0));
    if (b === 'check-in') {
      if (today) refuse(400, 'Already checked in today');
      const added = { id: state.nextId++, employeeId: Number(a), date: day(0), checkInTime: time, checkOutTime: null };
      state.attendance.push(added);
      return added;
    }
    if (!today) refuse(400, "You haven't checked in today");
    if (today.checkOutTime) refuse(400, 'Already checked out today');
    today.checkOutTime = time;
    return today;
  }
  return refuse(404, 'Not found');
}

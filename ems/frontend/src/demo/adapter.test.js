import assert from 'node:assert/strict';
import { beforeEach, test } from 'node:test';
import axios from 'axios';
import { demoAdapter, resetDemo } from './adapter.js';

const api = axios.create({ adapter: demoAdapter });
const as = async (who) => {
  const { data } = await api.post('/auth/login', { email: `${who}@ems.demo`, password: 'demo1234' });
  return { headers: { Authorization: `Bearer ${data.token}` } };
};
const refused = (promise, status) => assert.rejects(promise, (e) => e.response.status === status);
const balanceOf = async (id) => (await api.get('/employees', await as('admin'))).data.find((p) => p.id === id).annualLeaveBalance;

beforeEach(resetDemo);

test('wrong passwords and missing sign-in are refused', async () => {
  await refused(api.post('/auth/login', { email: 'admin@ems.demo', password: 'no' }), 401);
  await refused(api.get('/employees'), 401);
});

test('a manager approves leave, and the balance drops only then', async () => {
  const manager = await as('manager');
  const { data } = await api.get('/leave/manager/2/pending', manager);
  assert.deepEqual(data.map((r) => r.employee.fullName), ['Priya Nair', 'Rohan Das']);
  assert.equal(await balanceOf(3), 17);
  await api.put('/leave/2/approve', null, manager);
  assert.equal(await balanceOf(3), 15);
  await refused(api.put('/leave/2/approve', null, manager), 400);
});

test("a manager can't review another team or their own leave", async () => {
  const manager = await as('manager');
  await refused(api.put('/leave/4/approve', null, manager), 403);
  const own = await api.post('/leave/apply/2', { startDate: '2030-01-01', endDate: '2030-01-01', reason: '' }, manager);
  await refused(api.put(`/leave/${own.data.id}/approve`, null, manager), 403);
});

test('leave is limited by dates and balance', async () => {
  const employee = await as('employee');
  await refused(api.post('/leave/apply/3', { startDate: '2030-01-02', endDate: '2030-01-01' }, employee), 400);
  await refused(api.post('/leave/apply/3', { startDate: '2030-01-01', endDate: '2030-01-18' }, employee), 400);
});

test('check-in and check-out work once a day', async () => {
  const employee = await as('employee');
  await refused(api.post('/attendance/3/check-out', null, employee), 400);
  await api.post('/attendance/3/check-in', null, employee);
  await refused(api.post('/attendance/3/check-in', null, employee), 400);
  assert.ok((await api.post('/attendance/3/check-out', null, employee)).data.checkOutTime);
  await refused(api.get('/attendance/2/history', employee), 403);
});

test('new accounts are employees, and passwords are never returned', async () => {
  const { data } = await api.post('/auth/register', { fullName: 'New', email: 'new@x.demo', password: 'p', role: 'ADMIN' });
  assert.equal(data.role, 'EMPLOYEE');
  assert.ok(!JSON.stringify((await api.get('/employees', await as('admin'))).data).includes('password'));
});

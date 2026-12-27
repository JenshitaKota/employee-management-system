# Putting the app online

Free, and takes about 15 minutes. The React app and the API run together on Render, with the data in a PostgreSQL database on Neon.

## 1. Create the database

1. Sign up at [neon.tech](https://neon.tech) and create a project.
2. Press **Connect** and copy the connection string. It starts with `postgresql://`.

It contains a password, so don't share it or put it in a file here.

## 2. Start the app

1. Sign up at [render.com](https://render.com) with your GitHub account and let it see this repo.
2. Choose **New → Blueprint** and pick this repo.
3. Fill in the three values it asks for:
   - `DATABASE_URL`: the connection string from step 1
   - `EMS_ADMIN_EMAIL`: your own admin login
   - `EMS_ADMIN_PASSWORD`: a strong password you don't use anywhere else
4. Press **Apply** and wait for the first build.

## Good to know

- The free plan sleeps after 15 minutes without visitors. The next visit takes a minute or more to wake it.
- Visitors can use the sample logins `manager@ems.demo` and `employee@ems.demo`, password `demo1234`. To turn them off, delete `EMS_DEMO_PASSWORD` and `VITE_DEMO_PASSWORD` in Render, and delete the two people as Admin.
- It is a public demo, so don't enter real personal details.

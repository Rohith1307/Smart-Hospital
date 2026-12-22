# Netlify frontend with Railway backend

Netlify serves only the React frontend. The Java API and MySQL database stay on Railway. The current Railway site can remain available as a backup link.

1. Create a Netlify account on the Free plan and import the GitHub repository `Rohith1307/Smart-Hospital`.
2. The root `netlify.toml` sets the base directory to `frontend`, build command to `npm run build`, publish directory to `dist`, and sends application routes to `index.html`.
3. Before the first build, add these **build** environment variables in Netlify:

   ```text
   VITE_API_BASE_URL=https://smart-hospital-production-0686b77b.up.railway.app
   VITE_WS_URL=https://smart-hospital-production-0686b77b.up.railway.app
   ```

   These are public service addresses, not secrets. Do not put a JWT secret, database password, or Groq key in a `VITE_` variable. If the Railway address changes, update both variables and rebuild the Netlify site.
4. Deploy the site. Copy its HTTPS origin, such as `https://your-site.netlify.app`.
5. In Railway's `Smart-Hospital` service, change `CORS_ALLOWED_ORIGINS` to include **both** the Railway and Netlify origins, separated by a comma. For example:

   ```text
   CORS_ALLOWED_ORIGINS=https://smart-hospital-production-0686b77b.up.railway.app,https://your-site.netlify.app
   ```

   Redeploy the Railway service. Its WebSocket and API origin checks use this setting.
6. Test the Netlify home page, direct navigation to `/patient/appointments`, sign-in, and notifications. Use synthetic test accounts.

Netlify's static frontend can remain visible while Railway services sleep or run out of usage, but sign-in and records require Railway to be available.

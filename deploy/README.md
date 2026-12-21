# Free Oracle VM deployment

This deployment runs the frontend, Spring Boot backend, Python AI service, and MySQL on one Oracle Cloud Always Free Ubuntu VM. It is intended for **synthetic demonstration data**. Do not load the demo seed file into a public database.

## Accounts and VM

1. Create an [Oracle Cloud Free Tier account](https://www.oracle.com/cloud/free/) and choose a home region where an Always Free Ampere A1 VM is available. Oracle may require a card for identity verification.
2. Create an Ubuntu 24.04 **VM.Standard.A1.Flex** instance marked Always Free, using at most **2 OCPUs and 12 GB RAM**. Assign a public IPv4 address and keep the SSH private key. Oracle's [VM guide](https://docs.oracle.com/en-us/iaas/Content/Compute/tutorials/first-linux-instance/overview.htm) shows the console steps.
3. In the VM's Oracle network security list, allow inbound TCP **80** and **443**. Allow SSH **22** only from your own IP. Also enable ports 80 and 443 in the VM's firewall if it is enabled. Do not expose MySQL, backend port 8080, or AI port 8000 publicly.
4. Create a free hostname at [DuckDNS](https://www.duckdns.org/) and point it to the VM's public IP. Use that hostname as `PUBLIC_DOMAIN`. HTTPS issuance needs the hostname to resolve to the VM and ports 80 and 443 to be reachable.

## Install and start

Install Docker Engine and the Compose plugin using the [official Ubuntu instructions](https://docs.docker.com/engine/install/ubuntu/). On the VM, clone this repository and prepare the environment file:

```bash
git clone https://github.com/Rohith1307/Smart-Hospital.git
cd Smart-Hospital/deploy
cp production.env.example .env
chmod 600 .env
```

Edit `.env` on the VM. Set `PUBLIC_DOMAIN` to the DuckDNS hostname and set fresh random values for `DB_PASSWORD`, `DB_ROOT_PASSWORD`, and `JWT_SECRET`. Set a new Groq key in `GROQ_API_KEY`. Set a unique `BOOTSTRAP_ADMIN_EMAIL` and `BOOTSTRAP_ADMIN_PASSWORD`; the password must have at least 12 characters. Do not paste these secrets into chat or commit `.env`.

Then start the stack:

```bash
sudo docker compose --env-file .env -f compose.yaml config --quiet
sudo docker compose --env-file .env -f compose.yaml up -d --build
sudo docker compose --env-file .env -f compose.yaml ps
```

Open `https://your-name.duckdns.org`. Sign in using the bootstrap administrator email and password. The admin is created only if that email does not already exist; restarting the app does not reset the password. The database, backend, and AI service remain private on the Docker network. Caddy serves the frontend and HTTPS, and forwards API and WebSocket requests to the backend.

This is a fresh database. Existing accounts and records on your computer are not copied to the VM. New doctors and nurses can request accounts for the administrator to approve.

Check the backend health at `https://your-name.duckdns.org/api/triage/health`. In Care Guide, select **Use online AI** for hosted responses. If the AI service is temporarily unreachable, basic workspace navigation still works through the backend fallback.

## Updating

```bash
cd Smart-Hospital
git pull
cd deploy
sudo docker compose --env-file .env -f compose.yaml up -d --build
```

The MySQL data is stored in the `mysql_data` volume. Back up that volume before upgrades. Oracle Always Free VM capacity is not guaranteed, and idle VMs may be reclaimed; a free tier cannot guarantee 24/7 availability.

"""Synthetic API smoke check against the isolated local H2 stack."""
import datetime as dt
import os
import sys
import uuid
from urllib.parse import urlparse

import httpx
from playwright.sync_api import expect, sync_playwright

BASE = os.environ.get("MEDICORE_E2E_API", "http://127.0.0.1:18080")
if urlparse(BASE).hostname not in {"127.0.0.1", "localhost"}:
    raise SystemExit("This synthetic-data check only runs against a local API.")
STAMP = uuid.uuid4().hex[:8]
PASSWORD = "Test@1234"
client = httpx.Client(base_url=BASE, timeout=30)


def call(method, path, token=None, **kwargs):
    headers = {"Authorization": f"Bearer {token}"} if token else {}
    response = client.request(method, path, headers=headers, **kwargs)
    try:
        payload = response.json()
    except ValueError:
        raise AssertionError(f"{method} {path}: HTTP {response.status_code}, no JSON")
    if response.status_code >= 400:
        raise AssertionError(f"{method} {path}: HTTP {response.status_code}, {payload.get('message', '')}")
    return payload.get("data")


def login(email, password=PASSWORD):
    return call("POST", "/api/auth/login", json={"email": email, "password": password})


def main():
    with open(os.environ["MEDICORE_E2E_ADMIN_SECRET_FILE"], encoding="utf-8") as file:
        admin_password = file.read().strip()
    admin = login("e2e-admin@example.test", admin_password)
    admin_token = admin["token"]
    patient_email = f"e2e-patient-{STAMP}@example.test"
    doctor_email = f"e2e-doctor-{STAMP}@example.test"
    nurse_email = f"e2e-nurse-{STAMP}@example.test"
    patient = call("POST", "/api/auth/register", json={"fullName": "E2E Patient", "email": patient_email,
                "password": PASSWORD, "phone": "1234567890", "dateOfBirth": "1990-01-01"})
    patient = login(patient_email)
    patient_token = patient["token"]
    patient_id = patient["id"]
    for role, email in [("DOCTOR", doctor_email), ("NURSE", nurse_email)]:
        call("POST", "/api/auth/staff/register", json={"fullName": f"E2E {role.title()}",
             "email": email, "password": PASSWORD, "phone": "1234567890", "role": role,
             "professionalId": f"E2E-{role}-{STAMP}", "department": "E2E Medicine",
             "specialtyOrWard": "General Medicine"})
    pending = call("GET", "/api/admin/staff/pending", admin_token)
    for email in (doctor_email, nurse_email):
        match = next((item for item in pending if item["email"] == email), None)
        assert match, f"Staff request missing for {email}"
        call("PUT", f"/api/admin/staff/{match['id']}/approve", admin_token)
    doctor = login(doctor_email)
    nurse = login(nurse_email)
    doctor_token = doctor["token"]
    nurse_token = nurse["token"]
    print("PASS: patient registration, staff requests, admin approval, four role sign-ins")

    when = (dt.datetime.now() + dt.timedelta(days=3)).replace(hour=10, minute=0, second=0, microsecond=0)
    appointment = call("POST", "/api/doctors/me/appointments", doctor_token,
        json={"patientId": patient_id, "appointmentDateTime": when.isoformat(),
              "specialty": "General Medicine", "reason": "Synthetic E2E check"})
    patient_appointments = call("GET", "/api/patients/me/appointments", patient_token)
    assert any(item["id"] == appointment["id"] for item in patient_appointments)
    patient_notifications = call("GET", "/api/patients/me/notifications", patient_token)
    assert patient_notifications, "Patient did not receive appointment notification"
    print("PASS: doctor appointment appears in patient account with notification")

    triage = call("POST", "/api/patients/me/triage", patient_token,
        json={"primarySymptom": "E2E mild headache", "severityScore": 2, "age": 36})
    nurse_notifications = call("GET", "/api/nurses/me/notifications", nurse_token)
    assert any("assessment" in (n.get("title", "") + " " + n.get("message", "")).lower()
               for n in nurse_notifications), "Nurse assessment notification missing"
    print("PASS: patient assessment notifies nurse")

    note = call("POST", "/api/doctors/consultations", doctor_token,
        json={"patientId": patient_id, "subjective": "Synthetic E2E consultation",
              "assessment": "E2E check", "plan": "E2E check", "isPrivate": False})
    notes = call("GET", "/api/patients/me/consultations", patient_token)
    assert any(item["id"] == note["id"] for item in notes)
    prescription = call("POST", "/api/doctors/prescriptions", doctor_token,
        json={"patientId": patient_id, "medicationName": "E2E test medication",
              "dosage": "1 unit", "prescribedDate": dt.date.today().isoformat()})
    prescriptions = call("GET", "/api/patients/me/prescriptions", patient_token)
    assert any(item["id"] == prescription["id"] for item in prescriptions)
    print("PASS: doctor consultation and prescription appear in patient account")

    capabilities = call("GET", "/api/care-guide/capabilities", patient_token)
    reply = call("POST", "/api/care-guide/chat", patient_token,
                 json={"message": "Where are my appointments?", "allowOnline": False, "history": []})
    assert reply.get("reply"), "Care Guide did not reply"
    print(f"PASS: Care Guide capabilities and predefined reply (online available: {capabilities['onlineAvailable']})")

    with sync_playwright() as playwright:
        browser = playwright.chromium.launch(headless=True,
            executable_path=r"C:\Program Files\Google\Chrome\Application\chrome.exe")
        page = browser.new_page(viewport={"width": 390, "height": 844})
        page.on("pageerror", lambda error: print(f"BROWSER ERROR: {error}"))
        page.goto("http://127.0.0.1:5173/")
        page.get_by_role("link", name="Sign in", exact=True).first.click()
        page.wait_for_url("**/login", timeout=10000)
        page.get_by_label("Email address").fill(patient_email)
        page.get_by_label("Password", exact=True).fill(PASSWORD)
        page.get_by_role("button", name="Sign in", exact=True).click()
        page.wait_for_url("**/patient", timeout=15000)
        page.goto("http://127.0.0.1:5173/patient/notifications")
        expect(page.get_by_role("heading", name="Notifications")).to_be_visible(timeout=10000)
        page.get_by_role("button", name="Mark all as read").click()
        page.locator('#main-content a[href^="/patient/appointments"]').first.click()
        page.wait_for_url("**/patient/appointments**", timeout=10000)
        expect(page.get_by_text("Synthetic E2E check")).to_be_visible(timeout=10000)
        print("PASS: mobile browser sign-in, notifications, mark read, appointment deep link")
        browser.close()


if __name__ == "__main__":
    try:
        main()
    except Exception as exc:
        print(f"FAIL: {exc}", file=sys.stderr)
        raise

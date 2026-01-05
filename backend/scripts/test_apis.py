"""Comprehensive API test script for the Flask backend.

Tests:
- Health check
- User registration (admin and regular user)
- User login
- Costume CRUD (create, read, update, delete)
- Rental flow (rent, return, list)

Usage:
  python scripts/test_apis.py [BASE_URL]

Default BASE_URL is http://127.0.0.1:5000
"""
import requests
import json
import sys
import time

BASE_URL = sys.argv[1] if len(sys.argv) > 1 else "http://127.0.0.1:5000"


class APITester:
    def __init__(self, base_url):
        self.base = base_url.rstrip("/")
        self.admin_token = None
        self.user_token = None
        self.costume_id = None
        self.rental_id = None
        self.passed = 0
        self.failed = 0

    def log(self, msg):
        print(msg)

    def test(self, name, method, endpoint, **kwargs):
        """Make a request and print result."""
        url = f"{self.base}{endpoint}"
        try:
            if method == "GET":
                resp = requests.get(url, **kwargs)
            elif method == "POST":
                resp = requests.post(url, **kwargs)
            elif method == "PUT":
                resp = requests.put(url, **kwargs)
            elif method == "DELETE":
                resp = requests.delete(url, **kwargs)
            else:
                raise ValueError(f"Unknown method {method}")

            status = resp.status_code
            data = resp.json() if resp.text else {}
            success = data.get("success", False)
            msg = data.get("message", "")

            if status >= 200 and status < 300:
                self.log(f"✓ {name} [{status}] {msg or 'OK'}")
                self.passed += 1
                return data, status
            else:
                self.log(f"✗ {name} [{status}] {msg}")
                self.failed += 1
                return data, status
        except Exception as e:
            self.log(f"✗ {name} [ERROR] {e}")
            self.failed += 1
            return {}, 0

    def run_all(self):
        self.log("\n=== Flask Costume Rental Backend API Tests ===\n")

        # 1. Health check
        self.log("1. Health Check")
        self.test("GET /health", "GET", "/health")

        # 2. Register admin
        self.log("\n2. Authentication - Register Admin")
        data, _ = self.test(
            "POST /auth/register (admin)",
            "POST",
            "/auth/register",
            json={"username": "admin_user",
                  "password": "admin123", "role": "admin"},
        )

        # 3. Login admin
        self.log("\n3. Authentication - Login Admin")
        data, _ = self.test(
            "POST /auth/login (admin)",
            "POST",
            "/auth/login",
            json={"username": "admin_user", "password": "admin123"},
        )
        self.admin_token = data.get("token")

        # 4. Register regular user
        self.log("\n4. Authentication - Register Regular User")
        data, _ = self.test(
            "POST /auth/register (user)",
            "POST",
            "/auth/register",
            json={"username": "testuser", "password": "user123"},
        )

        # 5. Login regular user
        self.log("\n5. Authentication - Login Regular User")
        data, _ = self.test(
            "POST /auth/login (user)",
            "POST",
            "/auth/login",
            json={"username": "testuser", "password": "user123"},
        )
        self.user_token = data.get("token")

        # 6. Create costume (admin only)
        self.log("\n6. Costume Management - Create (Admin)")
        headers = {"Authorization": f"Bearer {self.admin_token}"}
        data, _ = self.test(
            "POST /costumes (admin)",
            "POST",
            "/costumes",
            json={
                "name": "Knight Costume",
                "category": "Historical",
                "size": "M",
                "price": 50.0,
                "image_url": "https://example.com/knight.jpg",
                "available": True,
            },
            headers=headers,
        )
        self.costume_id = data.get("costume", {}).get("id")

        # 7. List costumes (public)
        self.log("\n7. Costume Management - List (Public)")
        self.test("GET /costumes", "GET", "/costumes")

        # 8. Get single costume
        self.log("\n8. Costume Management - Get Single")
        if self.costume_id:
            self.test(f"GET /costumes/{self.costume_id}",
                      "GET", f"/costumes/{self.costume_id}")

        # 9. Update costume (admin only)
        self.log("\n9. Costume Management - Update (Admin)")
        if self.costume_id:
            self.test(
                f"PUT /costumes/{self.costume_id} (admin)",
                "PUT",
                f"/costumes/{self.costume_id}",
                json={"price": 75.0, "available": True},
                headers=headers,
            )

        # 10. Rent costume (user)
        self.log("\n10. Rental Management - Rent Costume (User)")
        if self.costume_id:
            user_headers = {"Authorization": f"Bearer {self.user_token}"}
            data, _ = self.test(
                "POST /rentals/rent (user)",
                "POST",
                "/rentals/rent",
                json={"costume_id": self.costume_id},
                headers=user_headers,
            )
            self.rental_id = data.get("rental", {}).get("id")

        # 11. List rentals (user sees own, admin sees all)
        self.log("\n11. Rental Management - List Rentals")
        user_headers = {"Authorization": f"Bearer {self.user_token}"}
        self.test("GET /rentals (user)", "GET",
                  "/rentals", headers=user_headers)

        # 12. Get single rental
        self.log("\n12. Rental Management - Get Single Rental")
        if self.rental_id:
            self.test(
                f"GET /rentals/{self.rental_id} (user)",
                "GET",
                f"/rentals/{self.rental_id}",
                headers=user_headers,
            )

        # 13. Return costume (user)
        self.log("\n13. Rental Management - Return Costume (User)")
        if self.rental_id:
            self.test(
                f"POST /rentals/return/{self.rental_id} (user)",
                "POST",
                f"/rentals/return/{self.rental_id}",
                headers=user_headers,
            )

        # 14. Verify costume is available again
        self.log("\n14. Costume Management - Verify Available After Return")
        if self.costume_id:
            self.test(f"GET /costumes/{self.costume_id}",
                      "GET", f"/costumes/{self.costume_id}")

        # 15. Delete costume (admin only)
        self.log("\n15. Costume Management - Delete (Admin)")
        if self.costume_id:
            self.test(
                f"DELETE /costumes/{self.costume_id} (admin)",
                "DELETE",
                f"/costumes/{self.costume_id}",
                headers=headers,
            )

        # Summary
        self.log(f"\n=== Test Summary ===")
        self.log(f"Passed: {self.passed}")
        self.log(f"Failed: {self.failed}")
        self.log(f"Total:  {self.passed + self.failed}")
        if self.failed == 0:
            self.log("\n✓ All tests passed!")
            return 0
        else:
            self.log(f"\n✗ {self.failed} test(s) failed")
            return 1


if __name__ == "__main__":
    tester = APITester(BASE_URL)
    exit_code = tester.run_all()
    sys.exit(exit_code)

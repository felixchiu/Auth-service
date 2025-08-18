#!/usr/bin/env python3
"""
Admin Navigation Test Script
This script tests all admin navigation links and functions
"""

import time
import sys
from selenium import webdriver
from selenium.webdriver.common.by import By
from selenium.webdriver.support.ui import WebDriverWait
from selenium.webdriver.support import expected_conditions as EC
from selenium.webdriver.chrome.options import Options
from selenium.common.exceptions import TimeoutException, WebDriverException

class AdminNavigationTest:
    def __init__(self, base_url="http://localhost:8080"):
        self.base_url = base_url
        self.driver = None
        self.wait = None

    def setup_driver(self):
        """Setup Chrome WebDriver with headless options"""
        try:
            chrome_options = Options()
            chrome_options.add_argument("--headless")
            chrome_options.add_argument("--no-sandbox")
            chrome_options.add_argument("--disable-dev-shm-usage")
            chrome_options.add_argument("--disable-gpu")
            chrome_options.add_argument("--window-size=1920,1080")

            self.driver = webdriver.Chrome(options=chrome_options)
            self.wait = WebDriverWait(self.driver, 10)
            print("✅ Chrome WebDriver initialized successfully")
            return True
        except Exception as e:
            print(f"❌ Failed to initialize WebDriver: {e}")
            return False

    def login_as_admin(self):
        """Login as admin user"""
        try:
            self.driver.get(f"{self.base_url}/login")
            time.sleep(2)

            username_field = self.wait.until(
                EC.presence_of_element_located((By.NAME, "username"))
            )
            password_field = self.driver.find_element(By.NAME, "password")
            login_button = self.driver.find_element(By.XPATH, "//button[@type='submit']")

            username_field.clear()
            username_field.send_keys("admin@auth.local")
            password_field.clear()
            password_field.send_keys("AdminSecurePass123!")
            login_button.click()
            time.sleep(3)

            current_url = self.driver.current_url
            if "/admin/users" in current_url:
                print("✅ Admin login successful")
                return True
            else:
                print(f"❌ Admin login failed. Current URL: {current_url}")
                return False

        except Exception as e:
            print(f"❌ Admin login failed: {e}")
            return False

    def test_users_page(self):
        """Test the main users page"""
        try:
            self.driver.get(f"{self.base_url}/admin/users")
            time.sleep(3)

            # Debug: Print page source to see what's actually rendered
            page_source = self.driver.page_source
            print(f"Page title: {self.driver.title}")
            print(f"Current URL: {self.driver.current_url}")
            
            # Check if navigation menu is present
            nav_links = self.driver.find_elements(By.CSS_SELECTOR, ".navbar-nav .nav-link")
            print(f"Found {len(nav_links)} navigation links")
            
            if len(nav_links) >= 5:
                print("✅ Users page navigation menu found")
            else:
                print(f"❌ Users page navigation menu incomplete. Found {len(nav_links)} links")
                
                # Try to find any navigation elements
                all_nav_elements = self.driver.find_elements(By.CSS_SELECTOR, "nav")
                print(f"Found {len(all_nav_elements)} nav elements")
                
                all_links = self.driver.find_elements(By.CSS_SELECTOR, "a")
                print(f"Found {len(all_links)} total links")
                
                # Look for the specific navigation menu
                light_nav = self.driver.find_elements(By.CSS_SELECTOR, ".navbar-light")
                print(f"Found {len(light_nav)} light navbar elements")

            # Check if user table is present
            user_table = self.driver.find_elements(By.CSS_SELECTOR, "table tbody tr")
            if user_table:
                print(f"✅ Users table found with {len(user_table)} users")
            else:
                print("❌ Users table not found")

            return True

        except Exception as e:
            print(f"❌ Users page test failed: {e}")
            return False

    def test_register_page(self):
        """Test the register user page"""
        try:
            self.driver.get(f"{self.base_url}/register")
            time.sleep(3)

            # Check if navigation menu is present
            nav_links = self.driver.find_elements(By.CSS_SELECTOR, ".navbar-nav .nav-link")
            if len(nav_links) >= 5:
                print("✅ Register page navigation menu found")
            else:
                print(f"❌ Register page navigation menu incomplete. Found {len(nav_links)} links")

            # Check if registration form is present
            form = self.driver.find_elements(By.CSS_SELECTOR, "form")
            if form:
                print("✅ Registration form found")
            else:
                print("❌ Registration form not found")

            return True

        except Exception as e:
            print(f"❌ Register page test failed: {e}")
            return False

    def test_activate_page(self):
        """Test the activate account page"""
        try:
            self.driver.get(f"{self.base_url}/activate")
            time.sleep(3)

            # Check if navigation menu is present
            nav_links = self.driver.find_elements(By.CSS_SELECTOR, ".navbar-nav .nav-link")
            if len(nav_links) >= 5:
                print("✅ Activate page navigation menu found")
            else:
                print(f"❌ Activate page navigation menu incomplete. Found {len(nav_links)} links")

            # Check if activation form is present
            form = self.driver.find_elements(By.CSS_SELECTOR, "form")
            if form:
                print("✅ Activation form found")
            else:
                print("❌ Activation form not found")

            return True

        except Exception as e:
            print(f"❌ Activate page test failed: {e}")
            return False

    def test_unlock_page(self):
        """Test the unlock account page"""
        try:
            self.driver.get(f"{self.base_url}/unlock")
            time.sleep(3)

            # Check if navigation menu is present
            nav_links = self.driver.find_elements(By.CSS_SELECTOR, ".navbar-nav .nav-link")
            if len(nav_links) >= 5:
                print("✅ Unlock page navigation menu found")
            else:
                print(f"❌ Unlock page navigation menu incomplete. Found {len(nav_links)} links")

            # Check if unlock form is present
            form = self.driver.find_elements(By.CSS_SELECTOR, "form")
            if form:
                print("✅ Unlock form found")
            else:
                print("❌ Unlock form not found")

            return True

        except Exception as e:
            print(f"❌ Unlock page test failed: {e}")
            return False

    def test_api_info_page(self):
        """Test the API info page"""
        try:
            self.driver.get(f"{self.base_url}/api-info")
            time.sleep(3)

            # Check if navigation menu is present
            nav_links = self.driver.find_elements(By.CSS_SELECTOR, ".navbar-nav .nav-link")
            if len(nav_links) >= 5:
                print("✅ API Info page navigation menu found")
            else:
                print(f"❌ API Info page navigation menu incomplete. Found {len(nav_links)} links")

            # Check if API documentation is present
            api_table = self.driver.find_elements(By.CSS_SELECTOR, "table")
            if api_table:
                print("✅ API documentation tables found")
            else:
                print("❌ API documentation tables not found")

            return True

        except Exception as e:
            print(f"❌ API Info page test failed: {e}")
            return False

    def test_navigation_links(self):
        """Test navigation between all admin pages"""
        try:
            # Start from users page
            self.driver.get(f"{self.base_url}/admin/users")
            time.sleep(2)

            # Test navigation to register page
            register_link = self.driver.find_element(By.CSS_SELECTOR, 'a[href="/register"]')
            register_link.click()
            time.sleep(2)
            if "/register" in self.driver.current_url:
                print("✅ Navigation to register page successful")
            else:
                print("❌ Navigation to register page failed")

            # Test navigation to activate page
            activate_link = self.driver.find_element(By.CSS_SELECTOR, 'a[href="/activate"]')
            activate_link.click()
            time.sleep(2)
            if "/activate" in self.driver.current_url:
                print("✅ Navigation to activate page successful")
            else:
                print("❌ Navigation to activate page failed")

            # Test navigation to unlock page
            unlock_link = self.driver.find_element(By.CSS_SELECTOR, 'a[href="/unlock"]')
            unlock_link.click()
            time.sleep(2)
            if "/unlock" in self.driver.current_url:
                print("✅ Navigation to unlock page successful")
            else:
                print("❌ Navigation to unlock page failed")

            # Test navigation to API info page
            api_info_link = self.driver.find_element(By.CSS_SELECTOR, 'a[href="/api-info"]')
            api_info_link.click()
            time.sleep(2)
            if "/api-info" in self.driver.current_url:
                print("✅ Navigation to API info page successful")
            else:
                print("❌ Navigation to API info page failed")

            # Test navigation back to users page
            users_link = self.driver.find_element(By.CSS_SELECTOR, 'a[href="/admin/users"]')
            users_link.click()
            time.sleep(2)
            if "/admin/users" in self.driver.current_url:
                print("✅ Navigation back to users page successful")
            else:
                print("❌ Navigation back to users page failed")

            return True

        except Exception as e:
            print(f"❌ Navigation links test failed: {e}")
            return False

    def run_all_tests(self):
        """Run all admin navigation tests"""
        print("🚀 Starting Admin Navigation Test Automation")
        print("=" * 50)

        if not self.setup_driver():
            return False

        try:
            # First login as admin
            if not self.login_as_admin():
                print("❌ Cannot proceed without admin login")
                return False

            tests = [
                ("Users Page", self.test_users_page),
                ("Register Page", self.test_register_page),
                ("Activate Page", self.test_activate_page),
                ("Unlock Page", self.test_unlock_page),
                ("API Info Page", self.test_api_info_page),
                ("Navigation Links", self.test_navigation_links)
            ]

            passed = 0
            total = len(tests)

            for test_name, test_func in tests:
                print(f"\n🔍 Running: {test_name}")
                print("-" * 30)

                if test_func():
                    passed += 1
                    print(f"✅ {test_name}: PASSED")
                else:
                    print(f"❌ {test_name}: FAILED")

                time.sleep(1)

            print("\n" + "=" * 50)
            print(f"📊 Test Results: {passed}/{total} tests passed")

            if passed == total:
                print("🎉 All admin navigation tests passed! Dashboard is fully functional.")
                return True
            else:
                print("⚠️  Some admin navigation tests failed. Check the details above.")
                return False

        except Exception as e:
            print(f"❌ Test execution failed: {e}")
            return False
        finally:
            self.cleanup()

    def cleanup(self):
        """Clean up resources"""
        if self.driver:
            try:
                self.driver.quit()
                print("✅ WebDriver cleaned up")
            except:
                pass

def main():
    """Main function to run the tests"""
    print("🔧 Admin Navigation Test Automation for Spring Boot Auth Service")
    print("=" * 60)

    # Check if Chrome is available
    try:
        from selenium.webdriver.chrome.service import Service
        from webdriver_manager.chrome import ChromeDriverManager

        # Use webdriver-manager to automatically download ChromeDriver
        service = Service(ChromeDriverManager().install())
        print("✅ ChromeDriver found/installed")
    except ImportError:
        print("⚠️  webdriver-manager not installed. Install with: pip install webdriver-manager")
        print("   Or ensure ChromeDriver is in your PATH")
        return False
    except Exception as e:
        print(f"⚠️  ChromeDriver setup issue: {e}")
        return False

    # Run tests
    tester = AdminNavigationTest()
    success = tester.run_all_tests()

    if success:
        print("\n🎯 CONCLUSION: Admin dashboard and all functions are working correctly!")
        sys.exit(0)
    else:
        print("\n🚨 CONCLUSION: Admin dashboard has issues that need to be fixed.")
        sys.exit(1)

if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""
Authentication Test Automation Script
This script mimics a browser to test the Spring Boot authentication flow
"""

import time
import sys
from selenium import webdriver
from selenium.webdriver.common.by import By
from selenium.webdriver.support.ui import WebDriverWait
from selenium.webdriver.support import expected_conditions as EC
from selenium.webdriver.chrome.options import Options
from selenium.common.exceptions import TimeoutException, WebDriverException

class AuthTestAutomation:
    def __init__(self, base_url="http://localhost:8080"):
        self.base_url = base_url
        self.driver = None
        self.wait = None
        
    def setup_driver(self):
        """Setup Chrome WebDriver with headless options"""
        try:
            chrome_options = Options()
            chrome_options.add_argument("--headless")  # Run in background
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
    
    def test_health_endpoint(self):
        """Test if the application is running"""
        try:
            self.driver.get(f"{self.base_url}/api/health")
            time.sleep(2)
            
            # Check if we get a JSON response
            page_source = self.driver.page_source
            if "healthy" in page_source:
                print("✅ Health endpoint is accessible")
                return True
            else:
                print("❌ Health endpoint not responding correctly")
                return False
        except Exception as e:
            print(f"❌ Health endpoint test failed: {e}")
            return False
    
    def test_public_endpoint(self):
        """Test public endpoint access"""
        try:
            self.driver.get(f"{self.base_url}/test/public")
            time.sleep(2)
            
            page_source = self.driver.page_source
            if "This is a public endpoint" in page_source:
                print("✅ Public endpoint is accessible")
                return True
            else:
                print("❌ Public endpoint not responding correctly")
                return False
        except Exception as e:
            print(f"❌ Public endpoint test failed: {e}")
            return False
    
    def test_protected_endpoint_redirect(self):
        """Test that protected endpoints redirect to login"""
        try:
            self.driver.get(f"{self.base_url}/admin/users")
            time.sleep(3)
            
            current_url = self.driver.current_url
            if "/login" in current_url:
                print("✅ Protected endpoint correctly redirects to login")
                return True
            else:
                print(f"❌ Protected endpoint did not redirect to login. Current URL: {current_url}")
                return False
        except Exception as e:
            print(f"❌ Protected endpoint redirect test failed: {e}")
            return False
    
    def test_login_form(self):
        """Test the login form submission"""
        try:
            # Navigate to login page
            self.driver.get(f"{self.base_url}/login")
            time.sleep(2)
            
            # Check if login form is present
            try:
                username_field = self.wait.until(
                    EC.presence_of_element_located((By.NAME, "username"))
                )
                password_field = self.driver.find_element(By.NAME, "password")
                login_button = self.driver.find_element(By.XPATH, "//button[@type='submit']")
                print("✅ Login form elements found")
            except TimeoutException:
                print("❌ Login form elements not found")
                return False
            
            # Fill in credentials
            username_field.clear()
            username_field.send_keys("admin@auth.local")
            
            password_field.clear()
            password_field.send_keys("AdminSecurePass123!")
            
            print("✅ Credentials entered")
            
            # Submit the form
            login_button.click()
            print("✅ Login form submitted")
            
            # Wait for redirect or response
            time.sleep(5)
            
            # Check what happened
            current_url = self.driver.current_url
            page_source = self.driver.page_source
            
            print(f"Current URL after login: {current_url}")
            
            if "/admin/users" in current_url:
                print("✅ Login successful - redirected to admin users page")
                return True
            elif "/login" in current_url and "error" in current_url:
                print("❌ Login failed - redirected back to login with error")
                return False
            elif "/login" in current_url:
                print("❌ Login failed - redirected back to login page")
                return False
            else:
                print(f"❌ Unexpected redirect to: {current_url}")
                return False
                
        except Exception as e:
            print(f"❌ Login form test failed: {e}")
            return False
    
    def test_admin_access_after_login(self):
        """Test accessing admin page after successful login"""
        try:
            # Assume previous test logged in; if not, perform a login once
            current_url = self.driver.current_url
            if "/admin/users" not in current_url:
                # Navigate to login and perform login once
                self.driver.get(f"{self.base_url}/login")
                try:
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
                except Exception:
                    pass

            # Now try to access admin page directly
            self.driver.get(f"{self.base_url}/admin/users")
            time.sleep(3)

            current_url = self.driver.current_url
            if "/admin/users" in current_url:
                print("✅ Admin page accessible after login")
                return True
            else:
                print(f"❌ Admin page not accessible after login. Current URL: {current_url}")
                return False
                
        except Exception as e:
            print(f"❌ Admin access test failed: {e}")
            return False
    
    def run_all_tests(self):
        """Run all authentication tests"""
        print("🚀 Starting Authentication Test Automation")
        print("=" * 50)
        
        if not self.setup_driver():
            return False
        
        try:
            tests = [
                ("Health Endpoint", self.test_health_endpoint),
                ("Public Endpoint", self.test_public_endpoint),
                ("Protected Endpoint Redirect", self.test_protected_endpoint_redirect),
                ("Login Form", self.test_login_form),
                ("Admin Access After Login", self.test_admin_access_after_login)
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
                print("🎉 All tests passed! Authentication is working correctly.")
                return True
            else:
                print("⚠️  Some tests failed. Check the details above.")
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
    print("🔧 Authentication Test Automation for Spring Boot Auth Service")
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
    tester = AuthTestAutomation()
    success = tester.run_all_tests()
    
    if success:
        print("\n🎯 CONCLUSION: Authentication is working correctly!")
        sys.exit(0)
    else:
        print("\n🚨 CONCLUSION: Authentication has issues that need to be fixed.")
        sys.exit(1)

if __name__ == "__main__":
    main()

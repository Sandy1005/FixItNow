# 🔐 Fix It Now - Admin Credentials

## Default Admin Account

Your application now has a **default admin account** that is automatically created when the backend starts.

---

## 🔑 Admin Login Credentials

```
Email:    adminfixitnow@gmail.com
Password: admin@1234
```

---

## 📍 How to Login

1. **Start your backend** (if not already running)
2. **Open** http://localhost:3000
3. **Click** "Admin Login" or navigate to http://localhost:3000/admin/login
4. **Enter** the credentials above
5. **Login** and access the admin dashboard

---

## 🛡️ Security Information

### Automatic Admin Creation
- The admin account is created **automatically** on application startup
- This is handled by the `AdminInitializer.java` class
- The admin is created only if it doesn't already exist
- Each time you restart the backend, the system checks for the admin account

### Admin Details
- **Name**: System Administrator
- **Email**: adminfixitnow@gmail.com
- **Role**: ADMIN
- **Phone**: +91-1234567890
- **Location**: Hyderabad, Telangana
- **Status**: Active & Verified

---

## ⚠️ IMPORTANT SECURITY NOTES

1. **Change Password**: The default password is visible in this file. For production, you should:
   - Implement a "change password" feature for the admin
   - Or modify the password directly in the database after first login
   - Or change the default password in `AdminInitializer.java` before deploying

2. **Single Admin**: The application ensures there is **only ONE admin account**
   - Email: admin@fixitnow.com
   - No other accounts can be created with the ADMIN role through normal registration
   - Additional admins can only be created programmatically

3. **Database Reset**: Since you're using H2 in-memory database with `ddl-auto=create-drop`:
   - The database is recreated on each restart
   - The admin account is recreated automatically
   - All data is lost when the backend stops (test mode only)

---

## 🎯 Admin Capabilities

Once logged in as admin, you can:

✅ **User Management**
- View all users (customers, providers, admins)
- Activate/Deactivate user accounts
- Delete users
- View user details and statistics

✅ **Provider Verification**
- Review provider registration requests
- Approve/Reject provider applications
- View verification documents
- Add rejection reasons

✅ **Service Management**
- View all services in the system
- Activate/Deactivate services
- Delete services
- Monitor service listings

✅ **Booking Management**
- View all bookings
- Monitor booking status
- Track booking history

✅ **Dispute Resolution**
- View all disputes
- Resolve customer-provider disputes
- Add admin notes
- Approve refunds

✅ **Analytics & Insights**
- View dashboard statistics
- Monitor platform activity
- Track user registrations
- Review booking trends

---

## 🔄 For Production Use

When deploying to production, you should:

1. **Change the Default Password**
   - Modify the `ADMIN_PASSWORD` constant in `AdminInitializer.java`
   - Use a strong, unique password
   - Consider using environment variables for the password

2. **Use a Persistent Database**
   - Switch from H2 to MySQL/PostgreSQL
   - Change `spring.profiles.active` from `test` to `production`
   - The admin will be created once and persist across restarts

3. **Implement Password Change Feature**
   - Add a "Change Password" option in the admin profile
   - Force password change on first login
   - Implement password complexity rules

4. **Add Two-Factor Authentication (Optional)**
   - Enhance security for the admin account
   - Use email or SMS verification

---

## 📝 Admin Account Creation Logic

The admin account is created by the `AdminInitializer` class located at:
```
fin/backend/src/main/java/com/fixitnow/config/AdminInitializer.java
```

This class implements `CommandLineRunner` which runs automatically on application startup.

### What Happens on Startup:
1. ✅ Check if admin exists by email
2. ✅ If not exists, create new admin user
3. ✅ Hash the password using BCrypt
4. ✅ Save to database
5. ✅ Display credentials in console

### Console Output:
You'll see this message in the backend console when the admin is created:
```
========================================
✅ DEFAULT ADMIN CREATED
========================================
Email: admin@fixitnow.com
Password: Admin@123
========================================
⚠️  IMPORTANT: Change the password after first login!
========================================
```

---

## 🧪 Testing Admin Features

### Test Workflow:
1. **Login as Admin**
   - Go to http://localhost:3000/admin/login
   - Use credentials: admin@fixitnow.com / Admin@123

2. **Register a Provider**
   - Open another browser/incognito window
   - Register as a provider with a certificate
   - Submit the registration

3. **Approve Provider (as Admin)**
   - Back in admin panel
   - Go to "Providers" or "Verifications"
   - Review the pending provider
   - Approve or reject with notes

4. **Monitor Activity**
   - View the admin dashboard
   - Check user statistics
   - Review all services and bookings

---

## 📞 Support

If you need to create additional admin accounts or modify the admin system:
1. Edit `AdminInitializer.java`
2. Rebuild the backend: `mvn clean package -DskipTests`
3. Restart the backend

---

**Last Updated**: January 29, 2026  
**Status**: Admin account active and ready to use ✅

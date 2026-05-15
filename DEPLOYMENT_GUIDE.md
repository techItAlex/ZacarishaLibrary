# 🚀 ZACARISHA LIBRARY - DEPLOYMENT GUIDE

## ⚠️ **IMPORTANT: DEPLOYMENT LIMITATIONS**

Your library system has **TWO PARTS**:
1. **Backend (Java)** - Needs a server to run
2. **Frontend (HTML/CSS/JS)** - Can be hosted anywhere
3. **Database (MySQL)** - Needs a database server

**Vercel/Netlify/GitHub Pages CANNOT host your full system** because they only support static files or serverless functions (Node.js/Python), NOT Java servers.

---

## 🎯 **DEPLOYMENT OPTIONS**

### **OPTION 1: CLOUD HOSTING (Recommended for Production)**
### **OPTION 2: LOCAL NETWORK (Easiest for School/Home)**
### **OPTION 3: HYBRID (Frontend on Vercel, Backend Elsewhere)**

---

## 📦 **OPTION 1: FULL CLOUD HOSTING**

### **Best For:** Production, public access, professional deployment

### **Services You'll Need:**
1. **Backend:** AWS EC2, Google Cloud, Azure, DigitalOcean, Heroku, Railway
2. **Database:** AWS RDS, Google Cloud SQL, Azure Database, PlanetScale, Railway
3. **Frontend:** Vercel, Netlify, GitHub Pages, Cloudflare Pages

---

### **1A. RAILWAY (Easiest Full-Stack Option)**

Railway supports Java + MySQL in one platform!

**Steps:**

#### **Step 1: Create Railway Account**
```
1. Go to https://railway.app
2. Sign up with GitHub
3. Click "New Project"
```

#### **Step 2: Deploy MySQL Database**
```
1. Click "+ New"
2. Select "Database"
3. Choose "MySQL"
4. Railway creates database automatically
5. Copy connection details:
   - Host
   - Port
   - Database name
   - Username
   - Password
```

#### **Step 3: Setup Your Code**

Create a `Procfile` in your project root:
```
web: java -cp ".:lib/*" SimpleServer
```

Create `railway.json`:
```json
{
  "build": {
    "builder": "nixpacks"
  },
  "deploy": {
    "startCommand": "cd src && javac -cp \".:../lib/*\" model/*.java util/*.java dao/*.java service/*.java SimpleServer.java && java -cp \".:../lib/*\" SimpleServer",
    "restartPolicyType": "on_failure"
  }
}
```

#### **Step 4: Update DBConnection.java**
```java
private static final String URL = System.getenv("DATABASE_URL");
private static final String USER = System.getenv("DATABASE_USER");
private static final String PASSWORD = System.getenv("DATABASE_PASSWORD");
```

#### **Step 5: Deploy**
```
1. Connect GitHub repository to Railway
2. Railway auto-deploys on push
3. Set environment variables:
   - DATABASE_URL
   - DATABASE_USER
   - DATABASE_PASSWORD
4. Access at: https://your-app.railway.app
```

**Cost:** $5-20/month

---

### **1B. AWS (Most Scalable)**

#### **Backend: AWS Elastic Beanstalk**
```
1. Package as WAR file or JAR
2. Upload to Elastic Beanstalk
3. Configure Java environment
4. Set port to 8080
```

#### **Database: AWS RDS (MySQL)**
```
1. Create RDS MySQL instance
2. Configure security groups
3. Update connection strings
```

#### **Frontend: AWS S3 + CloudFront**
```
1. Upload frontend to S3 bucket
2. Enable static website hosting
3. Add CloudFront for CDN
```

**Cost:** $10-50/month depending on usage

---

### **1C. HEROKU (Simple but Paid)**

#### **Step 1: Prepare Project**

Create `Procfile`:
```
web: cd src && java -cp ".:../lib/*:../target/*" SimpleServer
```

Create `pom.xml` (Maven):
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project>
    <modelVersion>4.0.0</modelVersion>
    <groupId>com.zacarisha</groupId>
    <artifactId>library</artifactId>
    <version>1.0</version>
    <dependencies>
        <dependency>
            <groupId>mysql</groupId>
            <artifactId>mysql-connector-java</artifactId>
            <version>9.6.0</version>
        </dependency>
    </dependencies>
</project>
```

#### **Step 2: Deploy**
```bash
heroku login
heroku create zacarisha-library
heroku addons:create jawsdb:kitefin  # MySQL addon
git push heroku main
```

**Cost:** $7/month for dyno + $10/month for database

---

## 🏠 **OPTION 2: LOCAL NETWORK DEPLOYMENT**

### **Best For:** School projects, home use, LAN access

This is the **EASIEST** option! Your system runs on one computer and others access it on the same network.

### **Step 1: Find Your Local IP**

**Windows:**
```cmd
ipconfig
```
Look for "IPv4 Address": e.g., `192.168.1.100`

**Mac/Linux:**
```bash
ifconfig
```
Look for "inet": e.g., `192.168.1.100`

### **Step 2: Update Frontend API URLs**

In all JS files (`login.js`, `signup.js`, `dashboard.js`, `admin.js`):

Change:
```javascript
const API_URL = 'http://localhost:8080/api';
```

To:
```javascript
const API_URL = 'http://192.168.1.100:8080/api';  // Use YOUR IP!
```

### **Step 3: Run Server**
```bash
cd src
java -cp ".;../lib/mysql-connector-j-9.6.0.jar" SimpleServer
```

### **Step 4: Access from Other Devices**

On the same WiFi network, anyone can access:
```
http://192.168.1.100:8080
```

**Requirements:**
- All devices on same WiFi
- Server computer must stay on
- MySQL must be running
- Firewall allows port 8080

**Cost:** $0 (Free!)

---

## 🌐 **OPTION 3: HYBRID DEPLOYMENT**

### **Best For:** Free frontend + local backend

Host frontend on Vercel, keep backend local/cloud.

### **Step 1: Deploy Frontend to Vercel**

#### **A. Prepare Frontend**
```bash
# Create a new folder with ONLY frontend files
mkdir vercel-deploy
cp -r frontend/* vercel-deploy/
cd vercel-deploy
```

#### **B. Update API URLs**

In all JS files, change to your backend URL:
```javascript
const API_URL = 'http://YOUR_BACKEND_IP:8080/api';
// or if backend is on cloud:
const API_URL = 'https://your-backend.railway.app/api';
```

#### **C. Deploy to Vercel**
```bash
npm install -g vercel
vercel login
vercel
```

Follow prompts:
- Project name: zacarisha-library
- Framework: None (static)
- Build command: (leave blank)
- Output directory: . (current directory)

**Result:** Frontend at `https://zacarisha-library.vercel.app`

### **Step 2: Keep Backend Running**

**Option A: Local Computer**
- Keep server running on your computer
- Use ngrok to expose to internet (see below)

**Option B: Railway/Heroku**
- Deploy backend separately to Railway/Heroku
- Update frontend API_URL

---

## 🔓 **EXPOSING LOCAL SERVER TO INTERNET (ngrok)**

If you want to keep backend on your computer but access from anywhere:

### **Step 1: Install ngrok**
```
Download from: https://ngrok.com/download
```

### **Step 2: Run ngrok**
```bash
ngrok http 8080
```

You'll get a URL like:
```
https://abc123.ngrok.io
```

### **Step 3: Update Frontend**
```javascript
const API_URL = 'https://abc123.ngrok.io/api';
```

**Limitations:**
- Free tier has random URLs that change
- Computer must stay on
- Limited bandwidth on free tier

**Cost:** Free (limited) or $8/month (pro)

---

## 📊 **COMPARISON TABLE**

| Option | Cost | Difficulty | Public Access | Best For |
|--------|------|------------|---------------|----------|
| Railway | $5-20/mo | Medium | ✅ Yes | Production |
| AWS | $10-50/mo | Hard | ✅ Yes | Enterprise |
| Heroku | $17/mo | Easy | ✅ Yes | Startups |
| Local Network | Free | Easy | ❌ LAN only | School/Home |
| Vercel + ngrok | $8/mo | Medium | ✅ Yes | Hybrid |
| Vercel + Railway | $5-20/mo | Medium | ✅ Yes | Best hybrid |

---

## ✅ **RECOMMENDED FOR YOU:**

### **For School Project / Presentation:**
→ **LOCAL NETWORK** (Free, easy, works for demo)

### **For Portfolio / Public Access:**
→ **RAILWAY** (Easiest full deployment)

### **For Learning / Free Option:**
→ **VERCEL (Frontend) + NGROK (Backend)** (Free but limited)

---

## 🔧 **CORS FIX FOR DEPLOYMENT**

When deploying, you'll need to fix CORS. Update `SimpleServer.java`:

```java
private static void setCORS(HttpExchange exchange) {
    exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
    // Change to your actual frontend URL for production:
    // exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "https://zacarisha-library.vercel.app");
    exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
    exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
}
```

---

## 📝 **DEPLOYMENT CHECKLIST**

### **Before Deploying:**
- [ ] Test locally first
- [ ] All features working
- [ ] Database has sample data
- [ ] Frontend connects to backend
- [ ] No hardcoded localhost URLs

### **During Deployment:**
- [ ] Update API_URL in all JS files
- [ ] Update DBConnection.java with production credentials
- [ ] Test CORS settings
- [ ] Setup environment variables
- [ ] Run database migrations

### **After Deployment:**
- [ ] Test login/signup
- [ ] Test borrowing books
- [ ] Test admin return
- [ ] Test rating system
- [ ] Check mobile responsiveness

---

## 🎯 **QUICK START GUIDE**

### **Want to deploy RIGHT NOW with minimal effort?**

**Use LOCAL NETWORK (5 minutes):**

```bash
# 1. Find your IP
ipconfig  # Windows
ifconfig  # Mac/Linux

# 2. Update ALL JS files (login.js, signup.js, dashboard.js, admin.js)
# Change: http://localhost:8080/api
# To: http://YOUR_IP:8080/api

# 3. Run server
cd src
java -cp ".;../lib/mysql-connector-j-9.6.0.jar" SimpleServer

# 4. Share with friends on same WiFi:
# http://YOUR_IP:8080
```

Done! ✅

---

## 🆘 **NEED HELP?**

**Common Issues:**

1. **"Cannot connect to server"**
   - Check server is running
   - Check API_URL is correct
   - Check firewall allows port 8080

2. **"CORS error"**
   - Update setCORS() method
   - Allow your frontend domain

3. **"Database connection failed"**
   - Check MySQL is running
   - Verify credentials
   - Check database exists

---

**Choose your deployment path and let me know if you need help with any specific option!** 🚀

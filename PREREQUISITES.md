# PREREQUISITES.md

# Cliniqo AI — Prerequisites & Environment Setup

> Complete checklist: verify, install, and configure all tools needed to run the project.
> For deployment and configuration after setup, see **DEPLOYMENT.md**.
> For quick-start commands, see **CLAUDE.md §2**.

---

## 1. Prerequisites Summary

| Tool        | Version | Required For   | Local | Cloud |
| ----------- | ------- | -------------- | ----- | ----- |
| Java (JDK)  | 21+     | Backend        | Yes   | No*   |
| Maven       | 3.9+    | Backend build  | Yes   | No*   |
| Node.js     | 18+     | Frontend       | Yes   | No*   |
| npm          | 9+      | Frontend deps  | Yes   | No*   |
| PostgreSQL   | 15+     | Database       | Yes   | No**  |
| Git         | 2.40+   | Version control| Yes   | Yes   |
| Docker      | 24+     | Containerize   | Optional | Yes |
| Railway CLI | Latest  | Backend deploy | No    | Yes   |
| Vercel CLI  | Latest  | Frontend deploy| No    | Optional |

\* Cloud builds use Docker — JDK/Maven/Node are inside the container.
\** Cloud uses Railway managed PostgreSQL — no local install needed.

---

## 2. Java (JDK 21)

### Check

```bash
java -version
```

**Expected output:** `openjdk version "21.x.x"` or higher.

### Install

**macOS (Homebrew):**

```bash
brew install openjdk@21

# Add to shell profile
echo 'export PATH="/opt/homebrew/opt/openjdk@21/bin:$PATH"' >> ~/.zshrc
source ~/.zshrc
```

**macOS (SDKMAN — recommended for managing multiple JDK versions):**

```bash
curl -s "https://get.sdkman.io" | bash
source "$HOME/.sdkman/bin/sdkman-init.sh"
sdk install java 21-tem
```

**Linux (Ubuntu/Debian):**

```bash
sudo apt update
sudo apt install openjdk-21-jdk
```

**Linux (SDKMAN):**

```bash
curl -s "https://get.sdkman.io" | bash
source "$HOME/.sdkman/bin/sdkman-init.sh"
sdk install java 21-tem
```

**Windows:**

```bash
# Download from https://adoptium.net/temurin/releases/?version=21
# Or use winget:
winget install EclipseAdoptium.Temurin.21.JDK
```

### Verify

```bash
java -version
javac -version
echo $JAVA_HOME
```

All three commands should return Java 21+. If `JAVA_HOME` is empty, set it:

```bash
# macOS (Homebrew)
export JAVA_HOME=$(/usr/libexec/java_home -v 21)

# Linux
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
```

---

## 3. Maven

### Check

```bash
mvn -version
```

**Expected output:** `Apache Maven 3.9.x` or higher.

> **Note:** The project includes Maven Wrapper (`./mvnw`), so a global Maven install is optional. The wrapper auto-downloads the correct version.

### Install (Optional — only if not using `./mvnw`)

**macOS:**

```bash
brew install maven
```

**Linux:**

```bash
sudo apt install maven
```

**SDKMAN (any OS):**

```bash
sdk install maven
```

### Verify

```bash
mvn -version
# Or using the wrapper (no global install needed):
cd backend
./mvnw -version
```

---

## 4. Node.js & npm

### Check

```bash
node -v
npm -v
```

**Expected output:** Node `v18.x.x`+ and npm `9.x.x`+.

### Install

**macOS (Homebrew):**

```bash
brew install node@18
```

**macOS/Linux (nvm — recommended for managing multiple Node versions):**

```bash
curl -o- https://raw.githubusercontent.com/nvm-sh/nvm/v0.39.7/install.sh | bash
source ~/.zshrc    # or ~/.bashrc
nvm install 18
nvm use 18
```

**Linux (Ubuntu/Debian):**

```bash
curl -fsSL https://deb.nodesource.com/setup_18.x | sudo -E bash -
sudo apt install -y nodejs
```

**Windows:**

```bash
# Download from https://nodejs.org/en/download/
# Or use winget:
winget install OpenJS.NodeJS.LTS
```

### Verify

```bash
node -v    # Should show v18.x.x+
npm -v     # Should show 9.x.x+
```

---

## 5. PostgreSQL

### Check

```bash
psql --version
pg_isready
```

**Expected output:** `psql (PostgreSQL) 15.x` or higher and `accepting connections`.

### Install

**macOS (Homebrew):**

```bash
brew install postgresql@15
brew services start postgresql@15

# Add to shell profile
echo 'export PATH="/opt/homebrew/opt/postgresql@15/bin:$PATH"' >> ~/.zshrc
source ~/.zshrc
```

**Linux (Ubuntu/Debian):**

```bash
sudo apt update
sudo apt install postgresql-15 postgresql-client-15
sudo systemctl start postgresql
sudo systemctl enable postgresql
```

**Windows:**

```bash
# Download from https://www.postgresql.org/download/windows/
# Or use winget:
winget install PostgreSQL.PostgreSQL.15
```

### Verify

```bash
psql --version          # Should show 15.x+
pg_isready              # Should show "accepting connections"
```

### Create Project Database

```bash
psql -U postgres
```

```sql
CREATE DATABASE cliniqo;
CREATE USER cliniqo WITH PASSWORD 'cliniqo_local';
GRANT ALL PRIVILEGES ON DATABASE cliniqo TO cliniqo;

\c cliniqo
GRANT ALL ON SCHEMA public TO cliniqo;
\q
```

### Verify Database Connection

```bash
psql -U cliniqo -d cliniqo -h localhost -c "SELECT 1;"
```

Should return `1` without errors.

---

## 6. Git

### Check

```bash
git --version
```

**Expected output:** `git version 2.40.x` or higher.

### Install

**macOS:**

```bash
# Usually pre-installed with Xcode CLI tools
xcode-select --install

# Or via Homebrew:
brew install git
```

**Linux:**

```bash
sudo apt install git
```

**Windows:**

```bash
winget install Git.Git
```

### Verify

```bash
git --version
git config --get user.name
git config --get user.email
```

If name/email are not set:

```bash
git config --global user.name "Your Name"
git config --global user.email "your.email@example.com"
```

---

## 7. Docker (Optional for Local, Required for Cloud)

### Check

```bash
docker --version
docker compose version
```

**Expected output:** `Docker version 24.x.x`+ and `Docker Compose version v2.x.x`+.

### Install

**macOS:**

```bash
# Download Docker Desktop from https://www.docker.com/products/docker-desktop/
# Or via Homebrew:
brew install --cask docker
```

**Linux (Ubuntu):**

```bash
sudo apt update
sudo apt install docker.io docker-compose-v2
sudo systemctl start docker
sudo systemctl enable docker

# Add your user to the docker group (avoids sudo)
sudo usermod -aG docker $USER
# Log out and back in for group change to take effect
```

**Windows:**

```bash
# Download Docker Desktop from https://www.docker.com/products/docker-desktop/
winget install Docker.DockerDesktop
```

### Verify

```bash
docker --version
docker run hello-world     # Should pull and run the test image
```

---

## 8. Railway CLI (Cloud Deploy Only)

### Check

```bash
railway --version
```

### Install

```bash
# macOS / Linux
npm install -g @railway/cli

# Or via Homebrew (macOS)
brew install railway
```

### Verify

```bash
railway --version
railway login              # Authenticate with Railway account
```

---

## 9. Vercel CLI (Cloud Deploy Only)

### Check

```bash
vercel --version
```

### Install

```bash
npm install -g vercel
```

### Verify

```bash
vercel --version
vercel login               # Authenticate with Vercel account
```

---

## 10. Full Verification Script

Run this to check everything at once:

```bash
echo "=== Cliniqo AI — Prerequisites Check ==="
echo ""

echo "Java:       $(java -version 2>&1 | head -1)"
echo "Maven:      $(mvn -version 2>&1 | head -1 || echo 'Not installed (use ./mvnw)')"
echo "Node.js:    $(node -v 2>&1 || echo 'NOT INSTALLED')"
echo "npm:        $(npm -v 2>&1 || echo 'NOT INSTALLED')"
echo "PostgreSQL: $(psql --version 2>&1 || echo 'NOT INSTALLED')"
echo "PG Status:  $(pg_isready 2>&1 || echo 'NOT RUNNING')"
echo "Git:        $(git --version 2>&1 || echo 'NOT INSTALLED')"
echo "Docker:     $(docker --version 2>&1 || echo 'Not installed (optional for local)')"
echo "Railway:    $(railway --version 2>&1 || echo 'Not installed (cloud only)')"
echo "Vercel:     $(vercel --version 2>&1 || echo 'Not installed (cloud only)')"

echo ""
echo "=== Database Check ==="
psql -U cliniqo -d cliniqo -h localhost -c "SELECT 'cliniqo DB: OK';" 2>&1 || echo "cliniqo DB: NOT CONFIGURED (see PREREQUISITES.md §5)"

echo ""
echo "=== Done ==="
```

---

## 11. Troubleshooting

| Problem | Solution |
| ------- | -------- |
| `java: command not found` | Install JDK 21 (§2) and ensure `JAVA_HOME` is set |
| `mvn: command not found` | Use `./mvnw` instead (wrapper included in project) |
| `node: command not found` | Install Node.js 18 (§4) |
| `psql: command not found` | Install PostgreSQL 15 (§5) and add to PATH |
| `pg_isready` says "no response" | Start PostgreSQL: `brew services start postgresql@15` or `sudo systemctl start postgresql` |
| `FATAL: role "cliniqo" does not exist` | Run the CREATE USER command in §5 |
| `FATAL: database "cliniqo" does not exist` | Run the CREATE DATABASE command in §5 |
| `docker: command not found` | Install Docker (§7) — optional for local development |
| `JAVA_HOME is not set` | Set it: `export JAVA_HOME=$(/usr/libexec/java_home -v 21)` |
| `nvm: command not found` | Source nvm: `source ~/.nvm/nvm.sh` or reinstall (§4) |

# IntelliJ IDEA Setup Guide - Airline Management System

This guide outlines the step-by-step process to import, configure, build, and run the **Airline Management System** backend project using **IntelliJ IDEA**.

---

## Prerequisites
Before you begin, ensure you have the following installed on your machine:
1. **Java Development Kit (JDK) 17**: We recommend Eclipse Temurin JDK 17, Amazon Corretto JDK 17, or Oracle JDK 17.
2. **IntelliJ IDEA**: Community Edition or Ultimate Edition.
3. **MySQL Server**: Installed locally or running via Docker, with a running instance on port `3306`.
4. **Git**: Installed and configured.

---

## Step 1: Open the Project in IntelliJ
1. Launch **IntelliJ IDEA**.
2. Click on **Open** (or **File > Open** if another project is already open).
3. Navigate to the project root folder: `c:\Users\SwethaShankar\airline`.
4. Select the folder and click **OK**.
5. If prompted, select **Open as Project** and choose to **Trust Project**.

IntelliJ will automatically detect that this is a **Maven** project. It will read `pom.xml` and start indexing and downloading dependencies. You can monitor this progress in the status bar at the bottom right.

---

## Step 2: Configure the SDK (JDK 17)
1. Go to **File > Project Structure...** (or press `Ctrl + Alt + Shift + S`).
2. Select **Project** under the *Project Settings* menu on the left.
3. In the **SDK** dropdown:
   - Select **JDK 17** if it is already installed and listed.
   - If not listed, click the dropdown, choose **Add SDK > Download JDK...**, select version `17` (e.g. Eclipse Temurin), and click **Download**.
4. Set the **Project language level** to `17 - SDK default` or `17 - Sealed classes, local variable syntax for lambda parameters`.
5. Click **Apply**, then **OK**.

---

## Step 3: Configure Database Settings
The project uses `src/main/resources/application.properties` to manage settings.

1. Open `src/main/resources/application.properties`.
2. Locate the database connection credentials:
   ```properties
   spring.datasource.url=${SPRING_DATASOURCE_URL:jdbc:mysql://localhost:3306/airline_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC}
   spring.datasource.username=${SPRING_DATASOURCE_USERNAME:root}
   spring.datasource.password=${SPRING_DATASOURCE_PASSWORD:root}
   ```
3. Update the password (`root` by default) to match your local MySQL Server password.
4. Ensure your local MySQL service is running. The database `airline_db` will be **created automatically** by Spring Boot on startup because of the connection parameter `createDatabaseIfNotExist=true`.

---

## Step 4: Add MySQL Data Source in IntelliJ (Optional but highly recommended)
To view and query your database directly inside IntelliJ:
1. Click on the **Database** tool window on the far-right side of the editor.
2. Click the **+** (Add) button at the top-left of the tool window.
3. Select **Data Source > MySQL**.
4. In the Data Source settings:
   - **Host**: `localhost`
   - **Port**: `3306`
   - **User**: `root`
   - **Password**: *Your MySQL password*
   - **Database**: `airline_db`
5. If there is a warning saying *Missing driver files*, click the **Download Driver** link.
6. Click **Test Connection**. Once a green checkmark appears, click **OK**.

---

## Step 5: Run the Application
1. Expand the project tree: `src > main > java > com > airline`.
2. Right-click on **`AirlineApplication.java`**.
3. Select **Run 'AirlineApplication.main()'** (or press `Shift + F10`).
4. In the console window at the bottom, you should see the Spring Boot startup logs.
5. Look for the following lines in the terminal output which confirm successful startup and auto-seeding:
   ```
   >>> SEED: Default admin created (username: 'admin', password: 'admin123')
   >>> SEED: Default user created (username: 'user', password: 'user123')
   >>> SEED: Default flights seeded successfully!
   Tomcat started on port 8080 (http) with context path ''
   Started AirlineApplication in X.XXX seconds
   ```

The application is now running locally at `http://localhost:8080`!

---

## Troubleshooting IntelliJ Common Issues

### 1. Compilation/Import Errors
If IntelliJ shows red lines or fails to find standard annotations (`@RestController`, `@Entity` etc.):
- Click the **Maven** tool window on the right side of the screen.
- Click the **Reload All Maven Projects** icon (the circular double arrows).
- Wait for dependencies to finish syncing.

### 2. Port 8080 Already In Use
If you get a `PortAlreadyInUseException` during startup:
- Either stop the other service running on port `8080`, or
- Change the port in `application.properties`: `server.port=9090` (or set a `PORT` environment variable).

### 3. Invalid Java Version Error
If you get `java: error: release version 17 not supported`:
- Open **File > Settings > Build, Execution, Deployment > Compiler > Java Compiler**.
- Ensure the *Project bytecode version* and *Target bytecode version* for the project modules are set to `17`.

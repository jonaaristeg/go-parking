# Parking Go

Web application to manage car parks in Donostia-San Sebastián. Built as a team project at Tecnun (Universidad de Navarra) in 2026.

## What it does

**Drivers** can sign up, register their vehicles, book a parking space, see free spaces in real time, cancel bookings, check their booking history and personal statistics, rate car parks and send suggestions.

**Car park owners** can follow the bookings of their car parks, see their history, manage reported issues and update their profile.

**Administrators** have their own home page to supervise the platform.

## Tech stack

- **Backend:** Java Servlets (`WEB-INF/classes`), deployed on a servlet container such as Apache Tomcat
- **Frontend:** HTML, CSS and JavaScript, with Ajax calls for live updates (booking status, confirmations, owner history)
- **Database:** Microsoft Access, accessed through JDBC-ODBC (`ConnectionUtils.java`)
- A scheduled task (`BookingStatusScheduler`) updates the status of bookings automatically

## Project structure

```
parking-go/
├── index.html, login.html, menu.html, about.html   # pages
├── style.css, logo.png, mapa_blanco_negro.png       # styles and images
└── WEB-INF/
    ├── web.xml                                      # servlet configuration
    └── classes/*.java                               # servlets and data classes
```

## Running it

1. Compile the `.java` files in `WEB-INF/classes` against the Servlet API.
2. Copy the folder into the `webapps` directory of Tomcat.
3. Create an ODBC data source called `goParking` that points to the Access database (not included in this repository).
4. Open `http://localhost:8080/parking-go/` in the browser.

## Team

Developed in a team as part of the Industrial Organization Engineering degree at Tecnun.

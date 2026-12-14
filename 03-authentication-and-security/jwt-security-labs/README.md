# Spring Boot JWT CSRF Lab

A deliberately vulnerable local application that demonstrates how a Cross-Site Request Forgery (CSRF) attack can succeed when authentication is stored in an automatically submitted cookie and the backend does not require a CSRF token.

## Learning objectives

This project demonstrates:

- how a Spring Boot backend creates and validates a JWT;
- how the backend sends the JWT to the browser in an `HttpOnly` cookie;
- how the browser automatically includes that cookie in matching requests;
- why `HttpOnly` prevents JavaScript from reading a cookie but does not prevent CSRF;
- how a page on another site can submit a form to the backend;
- why `SameSite`, CSRF tokens, and `Origin` validation are important.

## Project components

| Component | Address | Purpose |
|---|---|---|
| Spring Boot application | `http://localhost:8080` | Login, JWT creation, cookie authentication, and status storage |
| Legitimate frontend | `http://localhost:8080/csrf.html` | Signs in as Alice and reads her current status |
| Python demo page | `http://127.0.0.1:5050` | Automatically submits a cross-site form to the Spring backend |

`localhost` and `127.0.0.1` refer to the same computer, but browsers treat them as different hosts. This allows the project to simulate two different sites without contacting an external system.

## Simplified architecture

```text
Legitimate frontend
    |
    | POST /api/csrf/login
    v
Spring Boot backend
    |
    | Set-Cookie: csrf_session=<JWT>
    v
Browser stores HttpOnly cookie

Python demo page
    |
    | Automatically submits POST /api/csrf/change-status
    v
Browser automatically attaches csrf_session cookie
    |
    v
Spring validates JWT and changes Alice's status
```

## Why the application is vulnerable

The state-changing endpoint accepts a valid authentication cookie but does not require evidence that the request came from the legitimate frontend:

```http
POST /api/csrf/change-status
Cookie: csrf_session=<JWT>
Content-Type: application/x-www-form-urlencoded

status=Changed+through+CSRF
```

The backend validates the JWT and learns that the request belongs to Alice. However, it does not validate any of the following:

- a CSRF token;
- the request's `Origin` header;
- the request's `Referer` header.

The authentication is valid, but the intention behind the request is not verified.

## How the Python page works

The Python program starts a small HTTP server on `127.0.0.1:5050`. It returns an HTML page containing a form:
The form is submitted automatically when the page loads. The parameter name `status` matches the Spring controller parameter:
The Python page does not know, read, or steal the JWT. It only causes the browser to send a request to the Spring application. The browser decides whether a matching cookie should be included.

# Run the app

## Start the backend

Wait until Spring reports that the application has started on port `8080`. Then open:

```text
http://localhost:8080/csrf.html
```

## Start the Python demo page

Keep Spring Boot running and open a terminal.

```powershell
py csrf_attacker.py
```

Expected output:
```text
CSRF demo page: http://127.0.0.1:5050
```

Both programs must run at the same time.

## Fix the vulnerability

A production application should use multiple layers of protection.

### 1. Enable Spring Security CSRF protection

Spring Security can generate and validate CSRF tokens before a request reaches the controller. With CSRF protection enabled, the controller does not need to perform the comparison manually.

For a JavaScript frontend, a common design uses a separate CSRF token cookie and request header:

```text
Cookie: XSRF-TOKEN=<csrf-token>
Header: X-XSRF-TOKEN=<csrf-token>
```

Spring compares the submitted token with the expected token. A foreign HTML form cannot normally read the legitimate site's token and therefore receives `403 Forbidden`.

The authentication cookie and CSRF token have different purposes:

| Value | Purpose |
|---|---|
| `csrf_session` | Authenticates the user |
| `XSRF-TOKEN` | Proves that the request came through an authorized frontend context |

### 2. Use an appropriate `SameSite` policy

Prefer one of these settings when application requirements allow it:

```http
SameSite=Lax
```

or:

```http
SameSite=Strict
```

`SameSite` is a useful defense-in-depth measure, but it should not be the only CSRF protection for sensitive operations.

### 3. Validate the request origin

For state-changing requests, the backend can additionally verify that `Origin` matches the expected application origin. This is another layer and should be implemented carefully when legitimate reverse proxies or multiple trusted origins exist.

### 4. Keep safe HTTP methods read-only

These methods must not change application state:

```text
GET
HEAD
OPTIONS
TRACE
```

Use `POST`, `PUT`, `PATCH`, or `DELETE` for state-changing operations and protect them with CSRF validation.

### 5. Keep cookie protections

A corrected authentication cookie should still use appropriate attributes:

```http
HttpOnly; Secure; SameSite=Lax
```

CSRF protection does not replace HTTPS, `HttpOnly`, secure session expiration, authorization checks, or XSS prevention.

## Expected result after fixing CSRF

After CSRF protection is enabled:

- the legitimate frontend obtains a valid CSRF token;
- the legitimate frontend includes it in the state-changing request;
- Spring accepts the legitimate request;
- the Python form does not possess the token;
- Spring rejects the Python form with `403 Forbidden`;
- Alice's status remains unchanged.

## Limitations

This project is intentionally small:

- Alice is hard-coded instead of stored in a database.
- The status is stored only in memory and disappears when Spring restarts.
- The JWT signing key is a local demonstration value.
- There is no production-ready authentication or authorization architecture.
- The Python page targets only the local training application.

These choices make the CSRF data flow easier to study. They must not be copied into a production application.

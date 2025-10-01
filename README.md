# 🧠 Caching Proxy Server (Spring Boot + Picocli)

A simple **CLI-based caching proxy server** built with **Spring Boot** that forwards requests to an origin server and caches responses.  
Subsequent identical requests are served from cache, improving performance and reducing load on the origin.

---

Project Url - https://roadmap.sh/projects/caching-server

## 🚀 Features

- ✅ Run as a CLI tool using `--port` and `--origin`
- ✅ Forwards HTTP requests to origin
- ✅ Caches **GET** responses in memory
- ✅ Adds `X-Cache` response header:
  - `HIT` → served from cache
  - `MISS` → fetched from origin
  - `BYPASS` → non-GET requests (not cached)
- ✅ Clear the cache with a simple command
- ✅ Lightweight, no external dependencies

---

## 🧱 Project Structure

src/

└── main/

├── java/

│ └── com/example/

│ ├── CachingProxyCommand.java # CLI entrypoint

│ ├── ProxyApplication.java # Spring Boot app

│ ├── controller/

│ │ └── ProxyController.java # Request handling & caching logic

│ └── cache/

│ └── CacheManager.java # In-memory cache

└── application.yml


---

## ⚙️ Prerequisites

- **Java 17+**
- **Maven 3+**

---

## 🏗️ Build Instructions

Build the project with Maven:

```bash
mvn clean package
```
---

🚀 Run the Proxy Server

Use the CLI options to start the proxy:

java -jar target/caching-proxy-1.0.0.jar --port <PORT> --origin <ORIGIN_URL>

Example:
java -jar target/caching-proxy-1.0.0.jar --port 3000 --origin https://fake-json-api.mock.beeceptor.com


You’ll see output like:

🚀 Caching Proxy started on port 3000, forwarding to https://fake-json-api.mock.beeceptor.com

🧪 Example Usage
1️⃣ First Request (MISS)
curl -i http://localhost:3000/users


Response:

HTTP/1.1 200 OK
X-Cache: MISS
...

2️⃣ Second Request (HIT)
curl -i http://localhost:3000/users


Response:

HTTP/1.1 200 OK
X-Cache: HIT
...

Clear Cache

To clear the in-memory cache:

java -jar target/caching-proxy-1.0.0.jar --clear-cache


Output:

✅ Cache cleared!



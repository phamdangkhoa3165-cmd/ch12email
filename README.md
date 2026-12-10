# ch12email

Simple JSP and servlet email list example using PostgreSQL.

## Setup

1. Create the `murach` database.
2. Create a `users` table:

```sql
CREATE TABLE users (
    email VARCHAR(254) PRIMARY KEY,
    first_name VARCHAR(50),
    last_name VARCHAR(50)
);
```

3. Edit `src/main/webapp/META-INF/context.xml` and set the PostgreSQL
   `username` and `password` values.

4. Build and deploy:

```powershell
mvn clean package
```

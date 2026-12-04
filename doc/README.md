# Documentation screenshots

Capture real screenshots after starting the application locally. Do not use mock or generated screenshots. Save each screenshot in this `doc/` directory, preferably with the filenames below.

## Checklist

- [ ] `01-application-running.png` — application started successfully, showing the local server on port 8080.
- [ ] `02-get-all-customers.png` — `GET /api/customers` returns a customer list.
- [ ] `03-get-customer-by-id.png` — `GET /api/customers/{id}` returns one customer.
- [ ] `04-post-customer.png` — `POST /api/customers` creates a customer and returns 201.
- [ ] `05-put-customer.png` — `PUT /api/customers/{id}` updates a customer and returns 200.
- [ ] `06-delete-customer.png` — `DELETE /api/customers/{id}` returns 204.
- [ ] `07-filter-customers.png` — partial, case-insensitive filtering using `?name=...`.
- [ ] `08-not-found-error.png` — requesting a missing customer returns 404 with the JSON error.
- [ ] `09-customer-statistics.png` — `/api/customers/statistics` shows the database count and contributor ID.

Include the request URL, method, response status, and response body in Postman screenshots where applicable. Make sure screenshots do not expose private credentials or unrelated personal information.

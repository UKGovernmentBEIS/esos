
## Summary
<!-- What changed and why. 1–3 bullets. -->

-
-

## Type of change
- [X] Feature
- [ ] Bug fix
- [ ] Refactor / tech debt


## How to test - Curl
 <!-- Steps or curl calls a reviewer can run locally. Remove if not applicable. -->

 ```bash
 
 # Call the endpoint
 curl -X <METHOD> "http://localhost:8080/api/v1.0/<path>" \
   -H "Authorization: Bearer $TOKEN" \
   -H "Content-Type: application/json" \
   -d '{
     "<field>": "<value>"
   }'
```
**Expected response:** `200 OK`

```json
{
  "<field>": "<value>"
}
```

## Out of scope / follow-ups
<!-- Optional -->
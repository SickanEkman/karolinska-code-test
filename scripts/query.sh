
#!/usr/bin/env bash
docker exec -it postgres psql -U lab -d labdb -c "SELECT * FROM new_lab_results LIMIT 50;"

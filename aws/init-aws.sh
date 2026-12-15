#!/bin/sh
set -eu

create_database_secret() {
    name="$1"
    host="$2"
    if ! awslocal --region=us-east-1 secretsmanager describe-secret --secret-id "$name" >/dev/null 2>&1; then
        awslocal --region=us-east-1 secretsmanager create-secret --name "$name" \
            --secret-string '{"username":"postgres","password":"password","engine":"postgresql","host":"'"$host"'","port":5432,"dbInstanceIdentifier":"","driverClassName":"org.postgresql.Driver","database":"louisdb"}'
    fi
}

create_database_secret secret-rds-postgres-louis-use1-lcl localhost
create_database_secret secret-rds-postgres-louis-use1-lcl-compose postgres

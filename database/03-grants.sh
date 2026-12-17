#!/bin/bash
set -eu
MYSQL_PWD="$(cat /var/lib/local/root)" mysql --protocol=socket -uroot projectdb <<SQL
CREATE USER 'public_app'@'%' IDENTIFIED BY '$(cat /local/api/password)';
CREATE USER 'admin_app'@'%' IDENTIFIED BY '$(cat /local/admin/password)';
GRANT SELECT, INSERT, UPDATE, DELETE ON projectdb.users TO 'public_app'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE ON projectdb.posts TO 'public_app'@'%';
GRANT SELECT ON projectdb.admin_users TO 'admin_app'@'%';
GRANT SELECT ON projectdb.users TO 'admin_app'@'%';
GRANT SELECT ON projectdb.posts TO 'admin_app'@'%';
INSERT INTO admin_users(username,password) VALUES ('local_admin','$(cat /var/lib/local/operator)');
SQL

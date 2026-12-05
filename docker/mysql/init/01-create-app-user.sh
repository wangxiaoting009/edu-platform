#!/usr/bin/env bash
set -euo pipefail

# 仅在 MySQL 数据卷首次初始化时执行。
# 已有数据卷不会重复执行，请参考 README 的“已有数据卷”说明手动创建账号。
mysql --protocol=socket -uroot -p"${MYSQL_ROOT_PASSWORD}" <<-EOSQL
CREATE USER IF NOT EXISTS 'edu_app'@'%' IDENTIFIED BY '${EDU_DB_PASSWORD}';
GRANT ALL PRIVILEGES ON \`edu_platform\`.* TO 'edu_app'@'%';
FLUSH PRIVILEGES;
EOSQL

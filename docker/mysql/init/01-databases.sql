CREATE DATABASE IF NOT EXISTS auth;
CREATE DATABASE IF NOT EXISTS center;
CREATE DATABASE IF NOT EXISTS employee;
CREATE DATABASE IF NOT EXISTS schedule;
CREATE DATABASE IF NOT EXISTS punch;
CREATE DATABASE IF NOT EXISTS incident;
CREATE DATABASE IF NOT EXISTS report;

CREATE DATABASE IF NOT EXISTS auth_test;
CREATE DATABASE IF NOT EXISTS center_test;
CREATE DATABASE IF NOT EXISTS employee_test;
CREATE DATABASE IF NOT EXISTS schedule_test;
CREATE DATABASE IF NOT EXISTS punch_test;
CREATE DATABASE IF NOT EXISTS incident_test;
CREATE DATABASE IF NOT EXISTS report_test;

GRANT ALL PRIVILEGES ON auth.* TO 'presence'@'%';
GRANT ALL PRIVILEGES ON center.* TO 'presence'@'%';
GRANT ALL PRIVILEGES ON employee.* TO 'presence'@'%';
GRANT ALL PRIVILEGES ON schedule.* TO 'presence'@'%';
GRANT ALL PRIVILEGES ON punch.* TO 'presence'@'%';
GRANT ALL PRIVILEGES ON incident.* TO 'presence'@'%';
GRANT ALL PRIVILEGES ON report.* TO 'presence'@'%';

GRANT ALL PRIVILEGES ON auth_test.* TO 'presence'@'%';
GRANT ALL PRIVILEGES ON center_test.* TO 'presence'@'%';
GRANT ALL PRIVILEGES ON employee_test.* TO 'presence'@'%';
GRANT ALL PRIVILEGES ON schedule_test.* TO 'presence'@'%';
GRANT ALL PRIVILEGES ON punch_test.* TO 'presence'@'%';
GRANT ALL PRIVILEGES ON incident_test.* TO 'presence'@'%';
GRANT ALL PRIVILEGES ON report_test.* TO 'presence'@'%';
FLUSH PRIVILEGES;

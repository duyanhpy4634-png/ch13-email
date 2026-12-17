FROM tomcat:10.1-jdk21
COPY ROOT.war /usr/local/tomcat/webapps/ROOT.war
CMD ["sh", "-c", "export CATALINA_OPTS=\"-Ddb.url=$DB_URL -Ddb.user=$DB_USER -Ddb.pass=$DB_PASS\" && exec catalina.sh run"]

# Java_JSP_Servlet1
Web page I created for school project with Java, JSP, servlet and Oracle

The table-deletion endpoints are disabled because this demo has no authentication.
Do not deploy the historical `BriceWidgerPilot.war` or `BriceWidgerPilot.zip`:
they predate these security changes. Build a new deployment from the updated files.

The prepared-statement regression test in `tests/JavaBeanSecurityTest.java` uses
JDK 8 and the included Oracle JDBC driver; it does not require an Oracle server.

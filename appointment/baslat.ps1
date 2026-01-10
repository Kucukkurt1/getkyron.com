
$javaPath = "C:\Program Files\Microsoft\jdk-17.0.13.11-hotspot"
$env:JAVA_HOME = $javaPath
$env:Path = "$javaPath\bin;" + $env:Path
cd appointment
.\mvnw.cmd clean spring-boot:run


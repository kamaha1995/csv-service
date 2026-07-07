# Deployment (Azure App Service)

Diese Anwendung wird mithilfe des `azure-webapp-maven-plugin` direkt in Azure App Services deployt. Weitere Details findest du in der [offiziellen Dokumentation](https://github.com/microsoft/azure-maven-plugins/tree/develop/azure-webapp-maven-plugin).

## Voraussetzungen

* Installierte Java LTS-Version (passend zur pom.xml)
* Maven installiert
* Ein aktives Azure-Konto sowie die [Azure CLI](https://learn.microsoft.com/de-de/cli/azure/) (empfohlen für den Login)

---

## Schritte zum Deployment

### 1. Projekt konfigurieren (Einmalig)
Falls das Plugin noch nicht in der `pom.xml` hinterlegt ist, kannst du die Konfiguration interaktiv im Projektverzeichnis generieren lassen:

```bash
mvn com.microsoft.azure:azure-webapp-maven-plugin:2.14.1:config
```

**Hinweis**: Dieser Befehl fügt das Plugin und die benötigten Properties in deine `pom.xml` ein. Überprüfe und passe die Werte (wie Region und Java-Version) bei Bedarf an.

Beispiel-Konfiguration in der `pom.xml`:

```bash
<plugin>
    <groupId>com.microsoft.azure</groupId>
    <artifactId>azure-webapp-maven-plugin</artifactId>
    <version>2.14.1</version>
    <configuration>
        <schemaVersion>v2</schemaVersion>
        <resourceGroup>die-ressourcen-gruppen-name</resourceGroup>
        <appName>die-app-name</appName>
        <region>westeurope</region> <runtime>
            <os>Linux</os>
            <webContainer>Java SE</webContainer>
            <javaVersion>Java 21</javaVersion> </runtime>
        <deployment>
            <resources>
                <resource>
                    <type>jar</type>
                    <directory>${project.basedir}/target</directory>
                    <includes>
                        <include>*.jar</include>
                    </includes>
                </resource>
            </resources>
        </deployment>
    </configuration>
</plugin>
```

### 2. Anwendung deployen

1. Authentifizierung: Melde dich vor dem Deployment über die Konsole bei Azure an:

```bash
az login
```

(Solltest du mehrere Azure-Abonnements besitzen, wirst du im nächsten Schritt aufgefordert, das richtige Ziel-Abonnement auszuwählen.)

2. Artefakt bauen: Erstelle die aktuelle JAR-Datei:

```bash
mvn clean package
```

3. In Azure hochladen: Starte das Deployment mit folgendem Befehl:

```bash
mvn azure-webapp:deploy
```

### 3. Zugriff auf die Anwendung

Nach erfolgreichem Deployment wird die URL der Anwendung direkt in der Konsole ausgegeben. Alternativ findest du sie im Azure-Portal auf der Übersichtsseite deiner App Service-Ressource.

Ergänze den Pfad `/api/csv`, um den spezifischen Endpunkt aufzurufen:

Beispiel-URL:
`https://<die-app-name>.azurewebsites.net/api/csv`
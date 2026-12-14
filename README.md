# Gadget de Velocidad de Internet (JavaFX)

Widget flotante de escritorio desarrollado en Java y JavaFX que monitorea en tiempo real el **Ping**, la **Velocidad de Descarga** y la **Velocidad de Subida** mediante tacómetros analógicos.

## Características
- **Interfaz flotante circular y transparente:** Arrastrable por el escritorio y oculta en la barra de tareas de Windows.
- **Vigilancia automática de red:** Cambia el fondo translúcido a **verde** con conexión o **rojo** sin conexión, lanzando una prueba automática al reconectarse.
- **Semáforo de calidad:** Evalúa la conexión en 4 niveles (*Excelente*, *Buena*, *Regular* y *Mala*).
- **Multiplataforma:** Preparado para compilarse como instalador nativo en Windows (`.exe`) y Ubuntu/Debian (`.deb`).

## Requisitos
- JDK 21 o superior (con `jpackage`)
- Apache Maven 3.8+

## Ejecución en modo desarrollo
```bash
mvn clean javafx:run
```

## Empaquetar instalador en Windows (`.exe`)
*(Requiere WiX Toolset v5/v7 en el PATH)*
```powershell
mvn clean package dependency:copy-dependencies -DoutputDirectory=target/libs
mkdir build_input
copy target\TestDeVelocidad-1.0-SNAPSHOT.jar build_input\
copy target\libs\*.jar build_input\

jpackage --type exe --name "GadgetVelocidad" --input build_input --main-jar TestDeVelocidad-1.0-SNAPSHOT.jar --main-class com.mycompany.testdevelocidad.Launcher --win-shortcut --win-dir-chooser --dest dist_installer
```

## Empaquetar instalador en Ubuntu / Debian (`.deb`)
```bash
sudo apt update && sudo apt install -y openjdk-21-jdk maven fakeroot binutils
mvn clean package dependency:copy-dependencies -DoutputDirectory=target/libs
mkdir -p build_input
cp target/TestDeVelocidad-1.0-SNAPSHOT.jar build_input/
cp target/libs/*.jar build_input/

jpackage --type deb --name "gadget-velocidad" --input build_input --main-jar TestDeVelocidad-1.0-SNAPSHOT.jar --main-class com.mycompany.testdevelocidad.Launcher --linux-shortcut --dest dist_linux
sudo apt install ./dist_linux/gadget-velocidad_1.0_amd64.deb
```

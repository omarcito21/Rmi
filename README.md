# Calculadora de IMC distribuida con RMI

Proyecto Java/Maven que calcula el índice de masa corporal (IMC) mediante una arquitectura cliente-servidor. El cliente Swing envía peso y altura a un servicio remoto construido con Lipermi, y el servidor devuelve el índice y una clasificación general. La estructura sigue el patrón del proyecto de referencia, pero resuelve una problemática distinta a la liquidación de salario.

## Requisitos

- JDK 17 o posterior.
- Maven 3.8 o posterior.
- Acceso de red entre cliente y servidor por el puerto TCP `9007` (o el puerto alternativo configurado).

## Compilar y ejecutar las pruebas

Desde la carpeta del proyecto:

```bash
mvn clean test
```

## Iniciar el servidor

En una terminal:

```bash
mvn exec:java -Dexec.mainClass="org.example.servidor.Servidor"
```

El servidor usa el puerto `9007` de forma predeterminada. Para elegir otro:

```bash
mvn exec:java -Dexec.mainClass="org.example.servidor.Servidor" -Dexec.args="9010"
```

## Iniciar el cliente

En otra terminal de la misma máquina:

```bash
mvn exec:java -Dexec.mainClass="org.example.cliente.IMCCliente"
```

Para conectarse a un servidor remoto, indica host y puerto:

```bash
mvn exec:java -Dexec.mainClass="org.example.cliente.IMCCliente" -Dexec.args="192.168.1.20 9007"
```

Si cliente y servidor están en equipos distintos, permite el tráfico TCP entrante en el puerto elegido en el firewall del servidor.

## Funcionamiento

1. El cliente solicita peso en kilogramos y altura en metros.
2. El servidor valida que ambos valores sean finitos y mayores que cero.
3. Calcula `IMC = peso (kg) / altura² (m²)` y devuelve el resultado.
4. Clasificación implementada: menos de 18,5, **Bajo peso**; desde 18,5 y menos de 25, **Peso normal**; desde 25 y menos de 30, **Sobrepeso**; 30 o más, **Obesidad**.

La clasificación es orientativa para adultos y no constituye diagnóstico ni reemplaza una valoración profesional de salud.

## Estructura

- `org.example.rmi.lib`: contrato remoto y objeto serializable de intercambio.
- `org.example.servidor`: implementación de la lógica y proceso servidor.
- `org.example.cliente`: cliente gráfico Swing y conexión remota.
- `src/test`: pruebas de cálculo, categorías y validaciones.

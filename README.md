# CoopeTica R.L. — Sistema de Gestión

**Curso:** BIS04 — Programación II  
**Proyecto Programado — Universidad Latina de Costa Rica**

## Integrantes

- **Pablo Solano Quesada** — Carné: 202501133080
- **Gabriel Molina Guzmán** — Carné: 202501345027

## Descripción del sistema

CoopeTica R.L. es una aplicación de escritorio desarrollada en Java con interfaz gráfica Swing. Permite administrar sucursales, asociados, aportes, cuentas, préstamos y cuotas. También genera reportes y guarda la información en archivos de texto para recuperarla cuando se vuelve a ejecutar el programa.

## Requisitos para ejecutar el proyecto

- Java Development Kit (JDK) 25.
- Apache NetBeans IDE compatible con JDK 25.
- Git para clonar el repositorio.
- Sistema operativo compatible con Java y NetBeans.

## Instrucciones de ejecución

1. Clonar el repositorio mediante Git:

   ```bash
   git clone https://github.com/PabloSolanoQuesada/bis04-coopetica-solano-molina.git
   ```

2. Abrir Apache NetBeans.
3. Seleccionar **File > Open Project**.
4. Buscar la carpeta del repositorio clonado y seleccionar la subcarpeta **Coopetica**, donde se encuentra el proyecto de NetBeans.
5. Comprobar que el proyecto utiliza JDK 25.
6. Ejecutar **Clean and Build** para compilar el proyecto.
7. Seleccionar **Run Project** para iniciar la aplicación.
8. Utilizar la ventana principal para acceder a los módulos del sistema.

El programa utiliza archivos de texto para almacenar y recuperar los datos. La información se carga al iniciar y se guarda al cerrar la aplicación.

## Estado del proyecto

Los ocho módulos funcionales están implementados:

| Módulo | Estado |
|---|---|
| Sucursales | Implementado |
| Asociados | Implementado |
| Aportes | Implementado |
| Cuentas | Implementado |
| Préstamos | Implementado |
| Cuotas | Implementado |
| Persistencia | Implementado |
| Reportes | Implementado |

Los ocho módulos funcionales del sistema se encuentran implementados. Las funciones principales han sido probadas en NetBeans, incluyendo el almacenamiento y la recuperación de información mediante archivos de texto.

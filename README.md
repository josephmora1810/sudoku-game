# Sudoku Game - Android

Un juego de Sudoku moderno y funcional desarrollado en Kotlin para Android. Ofrece una experiencia de juego fluida con retos para diferentes niveles de habilidad.

## 🚀 Características

- **Dos Niveles de Dificultad**:
  - **Fácil (4x4)**: Ideal para principiantes o partidas rápidas.
  - **Difícil (9x9)**: El reto clásico con división de bloques 3x3.
- **Cronómetro en Tiempo Real**: Mide tu velocidad en cada partida.
- **Sistema de Validación Inteligente**:
  - Detecta números repetidos en filas, columnas y cuadrantes.
  - Resalta errores en color rojo automáticamente.
  - Permite soluciones alternativas válidas.
- **Récords y Estadísticas**:
  - Guarda tus **5 mejores tiempos** por cada dificultad.
  - Muestra tu "Mejor Tiempo" directamente en el menú principal.
  - Persistencia de datos local mediante `SharedPreferences`.
- **Interfaz Moderna**:
  - Uso de Material Design 3.
  - Diseño responsivo compatible con diferentes tamaños de pantalla.
  - Fondos personalizados y botones interactivos.

## 🛠️ Tecnologías Utilizadas

- **Lenguaje**: [Kotlin](https://kotlinlang.org/)
- **Entorno de Desarrollo**: Android Studio
- **UI**: XML Layouts con Material Components
- **Arquitectura**: ViewBinding para una gestión segura de vistas.
- **Almacenamiento**: SharedPreferences para persistencia de récords.

## 📦 Instalación y Uso

1. Clona este repositorio:
   ```bash
   git clone https://github.com/josephmora1810/sudokuGame.git
   ```
2. Abre el proyecto en **Android Studio**.
3. Sincroniza el proyecto con los archivos Gradle.
4. Ejecuta la aplicación en un emulador o dispositivo físico (API 31 o superior)

---
Desarrollado con ❤️ por *[*Joseph Mora/josephmora1810]**

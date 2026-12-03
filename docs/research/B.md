# H1 - Investigación y planificación del integrante B

## 1. Responsabilidades

El integrante B es responsable de los componentes
de votación, estructuras de datos para selección,
análisis de diversidad y aproximación de similitud.

## 2. Módulos

- VoteQueue.java
- BalancedExamples.java
- ModelAgenda.java
- ErrorGraph.java
- EnsembleRun.java
- OddSketch.java
- JaccardComparator.java

## 3. Semanas asignadas

- S03: Pila, cola circular y Deque.
- S06: Árbol AVL.
- S07: Min-Heap.
- S11: Grafo no dirigido y BFS.
- S12: DFS y componentes conexas.
- S13: Congelamiento de selección.

## 4. Investigación CS166

Opción seleccionada: Odd Sketches.

Baseline: Jaccard exacto sobre conjuntos de errores
de validación.

Se evaluará:
- Error absoluto medio (MAE).
- Cambio en el ranking de modelos.
- Macro-F1 del ensamble.
- Espacio utilizado.
- Estabilidad de selección.

## 5. Hipótesis

La aproximación mediante Odd Sketches permitirá
reducir el espacio utilizado para estimar la
similitud entre conjuntos de errores, manteniendo
una selección suficientemente estable bajo los
regímenes evaluados.

## 6. Evidencias previstas

- Implementación propia.
- Pruebas unitarias.
- Trazas de ejecución.
- Lectura técnica anotada.
- Commit y SHA.
- Comparación reproducible.
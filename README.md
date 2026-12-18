# Ensamble de clasificadores y diversidad de errores (G11) — integrante B

Implementación propia en Java, sin bibliotecas de entrenamiento ni de estructuras de datos, de los módulos de
**votación, selección por diversidad, grafo de desacuerdo y aproximación de similitud con Odd Sketches (CS166)**.
El flujo integrado con los módulos del integrante A está en el repositorio compartido del equipo:
https://github.com/KrishDev217/ensamble_de_clasificadores_y_diversidad_de_errores

## Requisitos

JDK 17 o superior (`javac` y `java`). No necesita red ni servicios externos.

## Compilar y ejecutar las pruebas

Desde la raíz del repositorio. En Git Bash o WSL:

```bash
mkdir -p build
javac --release 17 -encoding UTF-8 -d build src/*.java test/*.java
for t in TestS03 TestS06 TestS07 TestS11 TestS12 TestS13 TestJaccardComparator; do java -cp build $t || break; done
```

En PowerShell:

```powershell
New-Item -ItemType Directory -Force build | Out-Null
javac --release 17 -encoding UTF-8 -d build src/*.java test/*.java
foreach ($t in "TestS03","TestS06","TestS07","TestS11","TestS12","TestS13","TestJaccardComparator") { java -cp build $t; if ($LASTEXITCODE -ne 0) { break } }
```

Cada prueba imprime `OK - ...` y termina con código 0; si falla lanza una excepción y devuelve un código distinto de 0.

## Módulos, semanas y pruebas

| Semana | Archivo / método | Estructura | Prueba | Último commit (módulo / prueba) |
|---|---|---|---|---|
| S03 | `VoteQueue.java / processBatch` | Pila enlazada, cola circular y operaciones de extremos (Deque) | `TestS03` | `f09128f` / `2f2bf18` |
| S06 | `BalancedExamples.java / indexExamples` | Árbol AVL con alturas almacenadas | `TestS06` | `b380650` / `ec2045e` |
| S07 | `ModelAgenda.java / takeCandidate` | Min-heap binario sobre arreglo propio | `TestS07` | `bdf48d0` / `bdf48d0` |
| S11 | `ErrorGraph.java / measureDiversity`, `bfsDistances` | Grafo no dirigido: lista y matriz de adyacencia | `TestS11` | `e518d2d` / `d3ff9f3` |
| S12 | `ErrorGraph.java / groupModels`, `dfsRecursive`, `dfsIterative` | DFS con WHITE/GRAY/BLACK y componentes | `TestS12` | `e518d2d` / `21bbf5f` |
| S13 | `EnsembleRun.java / freezeSelection` | Selección congelada con huella SHA-256 | `TestS13` | `313e155` / `313e155` |
| CS166 | `OddSketch.java`, `JaccardComparator.java` | Odd Sketch sobre firmas MinHash frente a Jaccard exacto | `TestJaccardComparator` | `2f27310`, `447c2c9` / `54ad00a` |

Los SHA corresponden al último commit que modificó cada archivo; el SHA final de entrega es el registrado en H4.

## Contratos y decisiones

- **Desempate del ranking** (`ModelAgenda`): mayor diversidad, luego mayor macro-F1 y luego `pairId` en orden lexicográfico.
- **Voto** (`EnsembleRun.VoteEngine`): suma de pesos por clase; en empate exacto gana la clase 0. Pesos finitos y no negativos.
- **Macro-F1** (`EnsembleRun`): si el denominador de una clase es 0, su aporte es 0.0.
- **Grafo de desacuerdo** (`ErrorGraph`): hay arista entre dos modelos si `1 − Jaccard(errores) ≥ umbral`. El umbral por
  defecto es `ErrorGraph.DEFAULT_THRESHOLD = 0.5` y se puede declarar con `AdjacencyListGraph(nombres, errores, umbral)`,
  con umbral en (0, 1]. Los modelos se ordenan por nombre, los vecinos quedan en orden ascendente y los conjuntos de
  error se normalizan (orden y sin duplicados). Dos conjuntos vacíos tienen Jaccard 1.
- **BFS**: se marca al encolar; la fuente tiene distancia 0 y los inalcanzables −1. Costo O(V+E) en lista y O(V²) en matriz.
- **Componentes**: se calculan en la vista no dirigida e incluyen los modelos aislados como grupos de un elemento.
  Estar en el mismo componente no implica independencia estadística.
- **Odd Sketch**: `nBits` múltiplo de 64 (≥ 64) y `maxFill` en (0, 0.5). Si el conjunto de errores es vacío, el sketch se
  satura o la estimación queda fuera del régimen calibrado, se usa el respaldo exacto y se registra el motivo
  (`VACIO`, `SATURADO`, `FUERA_REGIMEN`).

## Invariantes que verifican las pruebas

- S11: lista y matriz representan las mismas relaciones con el mismo orden de vecinos; BFS da distancias mínimas con −1 en
  inalcanzables; las mutaciones (quitar, duplicar, lazo, fuera de rango) mantienen ambas representaciones consistentes.
- S12: DFS recursivo e iterativo visitan en el mismo orden; los tiempos de entrada y salida anidan en el camino activo; al
  terminar no queda ningún vértice GRAY; variar el umbral cambia la partición en componentes.
- S06: el AVL queda balanceado tras las rotaciones LL, RR, LR y RL.
- S07: el orden de extracción respeta el desempate; extraer de un heap vacío lanza excepción.
- S13: la selección congelada y su huella no cambian al permutar los datos de test.

## Investigación CS166 (Odd Sketches)

La ficha está en [`docs/research/B.md`](docs/research/B.md): lectura, afirmación explicada, supuestos, caso nuevo y resultados.
Los resultados crudos están en `results/` (ver la ficha para el comando que los regenera).

## Limitaciones conocidas

- El Odd Sketch está diseñado para similitudes altas (el paper recomienda `k = n / (4 (1 − J₀))`); con similitud baja el
  error relativo crece y, si `k` es grande para `n`, el sketch se satura y se recurre al respaldo exacto.
- Este repositorio contiene solo los módulos de B. El generador de datos, los clasificadores y las campañas completas
  (comparación voto uniforme frente a selección por diversidad) pertenecen al flujo integrado del repositorio compartido.
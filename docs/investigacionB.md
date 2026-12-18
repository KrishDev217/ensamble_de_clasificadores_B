# Ficha de investigación B: Odd Sketches (CS166, Handout 09, p. 15)

## Lectura verificable

Mitzenmacher, Pagh y Pham (2014), Efficient Estimation for High Similarities Using Odd Sketches.
https://www.rasmuspagh.net/papers/oddsketch.pdf
[COMPLETAR: secciones y páginas que leíste y tus anotaciones.]

## Qué se implementó (artefacto propio)

- `src/OddSketch.java`: firma MinHash de `k` funciones y vector de `nBits` bits donde cada par `(i, minhash_i)` voltea un bit.
- `src/JaccardComparator.java`: Jaccard exacto frente al estimado, con respaldo exacto registrado.
- Pruebas `X01` y `X02` (`bash test.sh --case X01`), benchmark `bash benchmark.sh --profile cs166 ...`.

## Afirmación de la fuente que debo poder explicar

El XOR de dos odd sketches es el odd sketch de la diferencia simétrica de los conjuntos subyacentes, y a partir de
la cantidad de bits activos `z` se estima el tamaño de esa diferencia. Aquí se aplica a las firmas MinHash:

- Dos conjuntos coinciden en la posición `i` con probabilidad J, y entonces el par `(i, minhash_i)` es igual y se cancela.
- Cada posición donde difieren aporta dos pares distintos, así que `|firma(A) Δ firma(B)| = 2 k (1 - J)`.
- Con `z` bits activos de `n`: `delta = -(n/2) ln(1 - 2z/n)` y `J_estimado = 1 - delta / (2k)`.

Verifica en el paper la fórmula exacta del estimador y su condición de validez; mi derivación puede diferir en detalles.

## Supuestos y condiciones de uso

- `z < n/2`; si no, el logaritmo no existe. Se declara saturación cuando `z/n >= maxFill` (0.45, provisional).
- `delta` debe ser pequeño frente a `n`. Es el régimen de alta similitud para el que se diseñó el sketch.
- Las funciones MinHash deben comportarse como permutaciones aleatorias. Un hash lineal `a*x+b mod p` sesgó la
  estimación con ids consecutivos (J real 0.82, media estimada 0.75 en 20 semillas); se reemplazó por un hash de mezcla de 64 bits.
- Un conjunto vacío no tiene firma MinHash: se usa Jaccard exacto (contrato 12.5).

## Caso nuevo para la defensa

Dos modelos con 60 errores cada uno y J = 0.1 (diversidad alta, justo lo que busca la selección). Con 128 bits y
k = 16 el error medio absoluto fue 0.217; con 512 bits y k = 64 fue 0.077. El sketch es peor justo donde la
selección por diversidad lo necesita, porque fue diseñado para similitudes altas.

## Resultados reproducibles (5 semillas, `results/cs166.csv`)

| Escenario | Bits | k | MAE final | Cambio del par elegido |
|---|---|---|---|---|
| C1 (540, normal) | 128 | 16 | 0.099 | 2 de 5 |
| C1 con 512 bits (control) | 512 | 64 | 0.048 | 1 de 5 |
| C2 (1620, adversarial) | 512 | 64 | 0.024 | 0 de 5 |
| C2 con 128 bits (control) | 128 | 16 | 0.064 | 4 de 5 |
| Solapamiento J=0.1 / 0.5 / 0.9 | 128 | 16 | 0.217 / 0.084 / 0.045 | n/a |
| Solapamiento J=0.1 / 0.5 / 0.9 | 512 | 64 | 0.077 / 0.051 / 0.026 | n/a |

Sin saturaciones ni respaldos en estas corridas (conjuntos de errores pequeños). Limitación para el informe: el error
crece cuando la similitud es baja, y con 128 bits el par elegido cambió en varias semillas.


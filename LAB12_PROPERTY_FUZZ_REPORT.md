# Лабораторна робота №12 — Property-Based and Fuzz Testing

## Реалізація

Тести додані у `src/test/java/ua/course/rental/RentalServicePropertyTest.java` на рівні `RentalService`. Production-функціональність не змінювалася.

Framework: jqwik 1.9.2.

## Properties / invariants

1. `total >= 0` і total дорівнює `dailyRate * quantity * days` для валідних generated inputs.
2. Premium late fee не більший за regular late fee для однакових generated inputs.
3. Персональне бізнес-правило меж SUT: `quantity` у `[1,20]`, `days` у `[1,30]`; значення поза межами відхиляються.

## Custom generator

`rentalScenarios()` комбінує generated `dailyRate`, `quantity`, `days` і `premium`. Генератор містить boundary values через діапазони, а jqwik додатково виконує shrinking до мінімального counterexample.

## Fuzz target

`fuzzDirtyNumericInputHasNoUnexpectedCrash` генерує брудні числові значення для Service. Budget — 300 cases, seed — `20261204`. Валідні дані обробляються, невалідні дають очікуваний `IllegalArgumentException`; неочікувані exceptions не допускаються.

PBT перевіряє бізнес-властивості, а fuzz перевіряє стійкість до неякісних input — це різні цілі.

## Reproducibility

Властивості мають фіксовані seeds: `20261201`, `20261202`, `20261203`; fuzz — `20261204`. При failure jqwik зберігає seed і shrunk input у test output. Окремий JUnit boundary regression test фіксує мінімальний валідний кейс `(100, 1, 1) -> 100`.

## Запуск

```powershell
mvn -B -Dtest=RentalServicePropertyTest test
```

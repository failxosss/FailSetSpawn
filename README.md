# FailSetSpawn

Plugin pro Paper 1.21.11 a Java 21.

## Sestavení na GitHubu

Rozbal ZIP do kořene repozitáře včetně složky `.github` a nahraj obsah na GitHub.
Po úspěšném běhu otevři **Actions → Build FailSetSpawn** a v části **Artifacts**
stáhni **FailSetSpawn**. Rozbal stažený artefakt a JAR vlož do složky `plugins`.

Lokálně lze plugin sestavit příkazem `mvn package` s JDK 21. JAR je ve složce `target`.

## Použití

- `/setspawn` uloží aktuální pozici i směr pohledu. Výchozí oprávnění `failsetspawn.setspawn` mají operátoři.
- `/spawn` teleportuje hráče na uložený spawn.
- Při prvním připojení se hráč automaticky teleportuje na uložený spawn.
- Při poklesu pod Y = 0 se hráč ve světě spawnu vrátí na spawn. Pro všechny světy nastav `void-rescue-all-worlds: true` v `plugins/FailSetSpawn/config.yml` a restartuj server.

Při kolizi příkazů s EssentialsSpawn můžeš použít `/failsetspawn:spawn` a `/failsetspawn:setspawn`.

// Lista de Exercícios I — Parte III (Kotlin)
// Yago Lobato, Daniel Trindade, Nathã Barbosa
//
// Como rodar:
//   kotlinc lista1.kt -include-runtime -d lista1.jar
//   java -jar lista1.jar
// Ou cole no https://play.kotlinlang.org/

import kotlin.random.Random

// =====================================================================
// 3.1. passwordClassification
// =====================================================================

fun passwordClassification(password: String): Pair<String, List<String>> {
    val especiais = "!@#$%^&*()-+"
    val criterios: List<Pair<String, Boolean>> = listOf(
        "tamanho"            to (password.length >= 8),
        "maiúscula"          to password.any { it.isUpperCase() },
        "minúscula"          to password.any { it.isLowerCase() },
        "dígito"             to password.any { it.isDigit() },
        "caractere especial" to password.any { it in especiais }
    )
    val pontos = criterios.count { it.second }
    val naoAtendidos = criterios.filter { !it.second }.map { it.first }
    val classificacao = when (pontos) {
        in 0..1 -> "Fraca"
        in 2..3 -> "Moderada"
        4       -> "Forte"
        else    -> "Muito Forte"
    }
    return classificacao to naoAtendidos
}

// =====================================================================
// 3.2. Tradução para Kotlin do Farkle (Parte II)
// =====================================================================

// 2.1 — list comprehension equivalente: List(n) { ... }
fun rolarDados(n: Int): List<Int> = List(n) { Random.nextInt(1, 7) }

// 2.2 — recursão em cauda com acumulador
tailrec fun contar(lst: List<Int>, alvo: Int, acc: Int = 0): Int =
    if (lst.isEmpty()) acc
    else contar(lst.drop(1), alvo, acc + if (lst.first() == alvo) 1 else 0)

// 2.3 — recursão pura (não cauda, mas as listas são curtas)
fun valoresUnicos(lst: List<Int>): List<Int> =
    if (lst.isEmpty()) emptyList()
    else {
        val resto = valoresUnicos(lst.drop(1))
        if (lst.first() in resto) resto else listOf(lst.first()) + resto
    }

// 2.4 — pontuação parcial referente ao valor 'num' no arranjo 'dados'
fun pontosPorNumero(dados: List<Int>, num: Int): Pair<Int, Int> {
    val n = contar(dados, num)
    val valorUnit = when (num) { 1 -> 100; 5 -> 50; else -> 0 }
    val valorTrinca = if (num == 1) 1000 else 100 * num
    return when {
        n == 6                              -> (2 * valorTrinca) to 6
        n >= 3 && (num == 1 || num == 5)    -> (valorTrinca + (n - 3) * valorUnit) to n
        n >= 3                              -> valorTrinca to 3
        num == 1 || num == 5                -> (n * valorUnit) to n
        else                                -> 0 to 0
    }
}

// 2.5 — definida via pontosPorNumero, com fold para acumular pares
fun pontuacaoJogada(dados: List<Int>): Pair<Int, Int> {
    if (dados.sorted() == listOf(1, 2, 3, 4, 5, 6)) return 1500 to 6
    return (1..6)
        .map { pontosPorNumero(dados, it) }
        .fold(0 to 0) { acc, p -> (acc.first + p.first) to (acc.second + p.second) }
}

// 2.6 — turno recursivo (tailrec)
tailrec fun turno(
    pontosRodada: Int,
    nDados: Int,
    escolha: (Int, Int) -> Boolean,
    verbose: Boolean = true
): Int {
    val dados = rolarDados(nDados)
    val (pontos, nPontuadores) = pontuacaoJogada(dados)
    val verbo = if (pontosRodada == 0) "Lança" else "Continua com"

    if (pontos == 0) {
        if (verbose) println("  $verbo $dados (0 pts) | ** FARKLE! Perdeu $pontosRodada pontos acumulados **")
        return 0
    }
    val novoAcumulado = pontosRodada + pontos
    val sobrantes = nDados - nPontuadores
    val restantes = if (sobrantes == 0) 6 else sobrantes
    if (verbose) println("  $verbo $dados ($pontos pts) | Acumulado: $novoAcumulado | Restantes: $restantes dados")

    if (!escolha(restantes, novoAcumulado)) {
        if (verbose) println("  Jogador PARA com $novoAcumulado pontos")
        return novoAcumulado
    }
    return turno(novoAcumulado, restantes, escolha, verbose)
}

// 2.7 — estratégias
@Suppress("UNUSED_PARAMETER")
fun escolhaAleatoria(nRestante: Int, pontos: Int): Boolean = Random.nextBoolean()

fun escolhaHeuristica(nRestante: Int, pontos: Int): Boolean {
    val limiares = mapOf(1 to 250, 2 to 350, 3 to 500, 4 to 700, 5 to 1000, 6 to 1500)
    return pontos < (limiares[nRestante] ?: 500)
}

// 2.8 — partida e simulação
tailrec fun partida(
    estrategia0: (Int, Int) -> Boolean,
    estrategia1: (Int, Int) -> Boolean,
    pontos: List<Int> = listOf(0, 0),
    jogador: Int = 0,
    pontuacaoMax: Int = 10000,
    verbose: Boolean = false
): Int? {
    if (pontos[0] >= pontuacaoMax || pontos[1] >= pontuacaoMax) {
        if (verbose) println("\nFIM DE JOGO! Placar final: Jogador 0: ${pontos[0]} | Jogador 1: ${pontos[1]}")
        return when {
            pontos[0] >= pontuacaoMax && pontos[1] >= pontuacaoMax ->
                if (pontos[0] > pontos[1]) 0 else if (pontos[1] > pontos[0]) 1 else null
            pontos[0] >= pontuacaoMax -> 0
            else -> 1
        }
    }
    if (verbose) println("\n- Jogador $jogador (Placar: ${pontos[0]}-${pontos[1]}) ---")
    val escolha = if (jogador == 0) estrategia0 else estrategia1
    val ptsRodada = turno(0, 6, escolha, verbose)
    val novosPontos = listOf(
        pontos[0] + if (jogador == 0) ptsRodada else 0,
        pontos[1] + if (jogador == 1) ptsRodada else 0
    )
    return partida(estrategia0, estrategia1, novosPontos, 1 - jogador, pontuacaoMax, verbose)
}

fun simular(n: Int = 1000): String {
    val vitorias = (1..n)
        .map { partida(::escolhaHeuristica, ::escolhaAleatoria) }
        .count { it == 0 }
    val pct = vitorias.toDouble() / n * 100
    return "Heurística venceu ${"%.2f".format(pct)}% das partidas contra aleatório."
}

// =====================================================================
// 3.3. Validação de pontuacaoJogada (>=10 casos)
// =====================================================================

data class CasoTeste(val entrada: List<Int>, val esperado: Pair<Int, Int>)

val casos = listOf(
    CasoTeste(listOf(1, 5, 2, 3, 4, 6), 1500 to 6), // sequência
    CasoTeste(listOf(2, 2, 3, 4, 4, 6), 0 to 0),    // jogada sem pontuação
    CasoTeste(listOf(1, 1, 1, 2, 3, 4), 1000 to 3), // trinca de 1
    CasoTeste(listOf(2, 2, 2, 4, 5, 6), 250 to 4),  // trinca de 2 + um 5
    CasoTeste(listOf(1, 5, 2, 2, 3, 4), 150 to 2),  // 1 + 5 isolados
    CasoTeste(listOf(2, 2, 2, 2, 2, 2), 400 to 6),  // seis 2 (duas trincas)
    CasoTeste(listOf(2, 2, 2, 3, 3, 3), 500 to 6),  // duas trincas distintas
    CasoTeste(listOf(4, 4, 4, 6, 6, 6), 1000 to 6), // duas trincas distintas
    CasoTeste(listOf(5, 6, 5, 6, 6, 6), 700 to 5),  // dois 5 + trinca de 6
    CasoTeste(listOf(1, 1, 1, 1, 1, 1), 2000 to 6), // seis 1
    CasoTeste(listOf(5, 5, 5, 5, 5, 5), 1000 to 6), // seis 5
    CasoTeste(listOf(1, 1, 5, 2, 3, 4), 250 to 3)   // dois 1 + um 5
)

fun rodarTestes() {
    val resultados = casos.map { caso ->
        val obtido = pontuacaoJogada(caso.entrada)
        Triple(caso, obtido, obtido == caso.esperado)
    }

    resultados.forEach { (caso, obtido, ok) ->
        val status = if (ok) "OK" else "FALHA"
        println("[$status] entrada=${caso.entrada} esperado=${caso.esperado} obtido=$obtido")
    }

    val passou = resultados.count { it.third }
    val falhou = resultados.size - passou
    println("\nTotal: ${resultados.size} | Passaram: $passou | Falharam: $falhou")

    val falhas = resultados.filter { !it.third }
    if (falhas.isEmpty()) {
        println("\nTodos os casos passaram — a tradução para Kotlin está consistente com a especificação Python.")
    } else {
        println("\nAnálise das falhas:")
        falhas.forEach { (caso, obtido, _) ->
            println(" - Entrada ${caso.entrada}: esperado ${caso.esperado}, obtido $obtido.")
            println("   Causas prováveis (a verificar nessa ordem):")
            println("     1. 'pontosPorNumero' não tratou seis-iguais como duas trincas")
            println("        (deveria devolver (2*valorTrinca, 6) quando contar(dados, num) == 6).")
            println("     2. Para num em {1,5}, os 'extras' (n-3) não foram contabilizados como singulares")
            println("        ao formar trinca (corrigir somando (n-3)*valorUnit ao valorTrinca).")
            println("     3. 'pontuacaoJogada' não verificou a sequência [1..6] antes de delegar a pontosPorNumero.")
            println("   Correção: aplicar a regra que faltou e re-rodar este conjunto de testes.")
        }
    }
}

// =====================================================================
// main: roda demos das três sub-tarefas
// =====================================================================

fun main() {
    println("===== 3.1. passwordClassification =====")
    val exemplos = listOf("abc", "Abc123", "Abc123!@", "ABCDEFGH", "Abcdefg1", "12345678")
    exemplos.forEach { p ->
        val (cls, faltas) = passwordClassification(p)
        println("password = '$p': ($cls, $faltas)")
    }

    println("\n===== 3.3. Validação de pontuacaoJogada =====")
    rodarTestes()

    println("\n===== 3.2. Simulação de Farkle (1000 partidas) =====")
    println(simular(1000))
}

package app.stele.domain

import app.stele.R

/**
 * The expedition dog (#2): he grows with the cleanings – every find dusted counts – and digs up a thing of the
 * expedition at each milestone. Nothing to feed, nothing to lose: he only ever goes forward.
 */
object Argo {
    /** Cleanings that make him a helper, a sniffer and the keeper of the dig. */
    val STAGES = listOf(0, 60, 250, 700)

    class Kit(val id: String, val at: Int, val pic: Int, val ru: String, val en: String, val lineRu: String, val lineEn: String, val acc: String)

    val KIT = listOf(
        Kit("bone", 10, R.drawable.kit_bone, "Косточка", "A bone", "Первая находка Арго. Никому её не отдаст.", "Argo's first find. He won't give it to anyone.", "косточку"),
        Kit("bandana", 25, R.drawable.kit_bandana, "Бандана", "A bandana", "Теперь он настоящий член экспедиции.", "Now he's a proper member of the expedition.", "бандану"),
        Kit("brush", 45, R.drawable.kit_brush, "Кисточка", "A brush", "Носит её в зубах, а пыль смахивает хвостом.", "He carries it in his teeth and dusts with his tail.", "кисточку"),
        Kit("trowel", 80, R.drawable.kit_trowel, "Мастерок", "A trowel", "Копать он умел и раньше, но с мастерком солиднее.", "He could dig before, but a trowel looks more serious.", "мастерок"),
        Kit("hat", 120, R.drawable.kit_hat, "Панама", "A sun hat", "От полуденного солнца на раскопе.", "Against the noon sun on the dig.", "панаму"),
        Kit("flask", 170, R.drawable.kit_flask, "Фляга", "A flask", "В долгую смену без воды никак.", "A long shift needs water.", "флягу"),
        Kit("satchel", 230, R.drawable.kit_satchel, "Сумка", "A satchel", "Для мелочей, которые нельзя потерять.", "For small finds that mustn't get lost.", "сумку"),
        Kit("lantern", 300, R.drawable.kit_lantern, "Фонарь", "A lantern", "Теперь можно спускаться в тёмные коридоры.", "Now the dark corridors are open to him.", "фонарь"),
        Kit("glass", 380, R.drawable.kit_glass, "Лупа", "A magnifier", "Чтобы разглядеть надпись на черепке.", "To read the writing on a shard.", "лупу"),
        Kit("compass", 470, R.drawable.kit_compass, "Компас", "A compass", "Дорогу он знает и так, но пусть будет.", "He knows the way anyway, but just in case.", "компас"),
        Kit("map", 570, R.drawable.kit_map, "Карта", "A map", "Он отметил на ней все твои раскопки.", "He has marked all your digs on it.", "карту"),
        Kit("scarab", 700, R.drawable.kit_scarab, "Скарабей", "A scarab", "Редчайшая находка. Говорят, хранит память.", "The rarest find. They say it keeps memory.", "скарабея"),
    )

    /** 0 puppy, 1 helper, 2 sniffer, 3 keeper of the dig. */
    fun stage(cleanings: Int) = STAGES.indexOfLast { cleanings >= it }.coerceAtLeast(0)

    /** The drawing for a stage: dog_0..3; 4 digging, 5 asleep. */
    val FRAMES = listOf(R.drawable.dog_0, R.drawable.dog_1, R.drawable.dog_2, R.drawable.dog_3)
    val DIGGING = R.drawable.dog_4
    val ASLEEP = R.drawable.dog_5

    fun found(cleanings: Int) = KIT.filter { cleanings >= it.at }
    fun next(cleanings: Int) = KIT.firstOrNull { cleanings < it.at }

    /** Things dug up while the count went from [before] to [after]: shown at the end of a cleaning. */
    fun dugUp(before: Int, after: Int) = KIT.filter { it.at in (before + 1)..after }

    /** «1 расчистка», «3 расчистки», «20 расчисток». */
    fun cleaningsRu(n: Int): String {
        val m10 = n % 10; val m100 = n % 100
        val w = when { m10 == 1 && m100 != 11 -> "расчистка"; m10 in 2..4 && m100 !in 12..14 -> "расчистки"; else -> "расчисток" }
        return "$n $w"
    }

    /** Asleep late at night and early in the morning. */
    fun asleep(hour: Int) = hour >= 23 || hour < 6
}

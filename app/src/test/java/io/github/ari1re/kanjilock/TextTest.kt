package io.github.ari1re.kanjilock

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TextTest {
    @Test fun parsesDictionaryTokens() {
        val t = TokenParser.parse("毎日[mainichi] 日本語[nihongo] を[o] 勉強します[benkyou shimasu] 。")
        assertEquals(5, t.size)
        assertEquals(Token("勉強します", "benkyou shimasu"), t[3])
        assertEquals(Token("。", ""), t[4])
        assertTrue(t[0].hasKanji)
        assertTrue(!t[2].hasKanji)
    }

    @Test fun kanaToRomaji() {
        assertEquals("nihongo", Kana.toRomaji("にほんご"))
        assertEquals("kyou", Kana.toRomaji("きょう"))
        assertEquals("gakkou", Kana.toRomaji("がっこう"))
        assertEquals("matcha", Kana.toRomaji("まっちゃ"))
        assertEquals("koohii", Kana.toRomaji("コーヒー"))
        assertEquals("shashin", Kana.toRomaji("しゃしん"))
        assertEquals("fairu", Kana.toRomaji("ファイル"))
    }

    @Test fun furiganaPlainAndKana() {
        val s = "私[わたし]は 日本語[にほんご]を 勉強[べんきょう]する"
        assertEquals("私は日本語を勉強する", Furigana.plain(s))
        assertEquals("わたしはにほんごをべんきょうする", Furigana.kana(s))
        assertEquals("I like it", Furigana.plain("I like it"))
    }

    @Test fun furiganaTokens() {
        val t = Furigana.tokens("私[わたし]は 日本語[にほんご]を 勉強[べんきょう]する。")
        assertEquals(
            listOf(
                Token("私", "watashi", "わたし"), Token("は", "wa"), Token("日本語", "nihongo", "にほんご"), Token("を", "o"),
                Token("勉強", "benkyou", "べんきょう"), Token("する", "suru"), Token("。", ""),
            ),
            t,
        )
    }

    @Test fun parsesKanaReadings() {
        val t = TokenParser.parse("駅[eki|えき] まで[made] 行きます[ikimasu|いきます] 。")
        assertEquals(Token("行きます", "ikimasu", "いきます"), t[2])
        assertEquals("", t[1].kana)
    }

    @Test fun furiganaSitsOnlyOnKanji() {
        assertEquals(listOf("行" to "い", "きます" to ""), Ruby.align("行きます", "いきます"))
        assertEquals(listOf("お" to "", "名前" to "なまえ"), Ruby.align("お名前", "おなまえ"))
        assertEquals(listOf("間" to "ま", "に" to "", "合" to "あ", "いました" to ""), Ruby.align("間に合いました", "まにあいました"))
        assertEquals(listOf("実" to "じつ", "は" to ""), Ruby.align("実は", "じつわ"))
        assertEquals(listOf("ください" to ""), Ruby.align("ください", ""))
        assertEquals(listOf("日本語" to "にほんご"), Furigana.tokens("日本語[にほんご]を")[0].ruby)
    }
}

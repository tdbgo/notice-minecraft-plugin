package com.playcity.notice;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class NoticeLocalizerTest {
    private final NoticeLocalizer korean = new NoticeLocalizer(NoticeLanguage.KOREAN);
    private final NoticeLocalizer english = new NoticeLocalizer(NoticeLanguage.ENGLISH);
    private final NoticeLocalizer chinese = new NoticeLocalizer(NoticeLanguage.CHINESE_SIMPLIFIED);
    private final NoticeLocalizer japanese = new NoticeLocalizer(NoticeLanguage.JAPANESE);
    private final NoticeLocalizer french = new NoticeLocalizer(NoticeLanguage.FRENCH);

    @Test
    void keepsKoreanMessagesUnchanged() {
        assertEquals("설정을 다시 불러왔습니다.", korean.localize("설정을 다시 불러왔습니다."));
        assertEquals("한국어 (ko)", korean.displayName());
    }

    @Test
    void translatesStatusAndHelpMessages() {
        assertEquals("Notice 3.1.0 status", english.localize("Notice 3.1.0 상태"));
        assertEquals(
                "Notices: 2 · every 30 seconds · random",
                english.localize("공지: 2개 · 30초마다 · 무작위")
        );
        assertEquals(
                "Usage: /notice add <message...>",
                english.localize("사용법: /notice add <문구...>")
        );
        assertEquals("English (en)", english.displayName());
    }

    @Test
    void translatesValidationAndFailureMessages() {
        assertEquals(
                "language must be one of: ko or en.",
                english.localize("language 값은 ko 또는 en 중 하나여야 합니다.")
        );
        assertEquals(
                "language change failed. Check the server console.",
                english.localize("language 변경에 실패했습니다. 서버 콘솔을 확인하세요.")
        );
    }

    @Test
    void translatesDatabaseGenericMessagesForPostgresMode() {
        assertEquals(
                "The database storage is not ready.",
                english.localize("DB 저장소가 준비되지 않았습니다.")
        );
        assertEquals(
                "PostgreSQL · ready",
                english.localize("PostgreSQL · 정상")
        );
        assertEquals(
                "正在启动数据库同步...",
                chinese.localize("DB 동기화를 시작합니다...")
        );
        assertEquals(
                "DB同期が完了しました（全 3 件）。",
                japanese.localize("DB 동기화를 완료했습니다. (총 3개)")
        );
        assertEquals(
                "Enregistrement du préfixe commun dans la base…",
                french.localize("공통 prefix를 DB에 저장하는 중입니다...")
        );
    }

    @Test
    void preservesUserAuthoredContentInsideTranslatedMessages() {
        assertEquals(
                "Notice 1 was deleted: 서버 점검 안내",
                english.localize("1번 공지를 삭제했습니다: 서버 점검 안내")
        );
    }

    @Test
    void neverLeaksAnUnknownKoreanSystemMessageInEnglishMode() {
        String translated = english.localize("아직 번역 목록에 없는 내부 문구");
        assertFalse(translated.matches(".*[가-힣].*"));
    }

    @Test
    void translatesStatusHelpAndValidationIntoAdditionalLanguages() {
        assertEquals(
                "公告：2 条 · 每 30 秒 · 随机",
                chinese.localize("공지: 2개 · 30초마다 · 무작위")
        );
        assertEquals(
                "使用法：/notice add <メッセージ...>",
                japanese.localize("사용법: /notice add <문구...>")
        );
        assertEquals(
                "language 必须是以下值之一：ko、en、zh-cn、ja、fr。",
                chinese.localize("language 값은 ko 또는 en 또는 zh-cn 또는 ja 또는 fr 중 하나여야 합니다.")
        );
        assertEquals(
                "language は ko、en、zh-cn、ja、fr のいずれかで指定してください。",
                japanese.localize("language 값은 ko 또는 en 또는 zh-cn 또는 ja 또는 fr 중 하나여야 합니다.")
        );
        assertEquals(
                "language doit être l’une des valeurs suivantes : ko, en, zh-cn, ja ou fr.",
                french.localize("language 값은 ko 또는 en 또는 zh-cn 또는 ja 또는 fr 중 하나여야 합니다.")
        );
    }

    @Test
    void exposesNativeDisplayNames() {
        assertEquals("简体中文 (zh-cn)", chinese.displayName());
        assertEquals("日本語 (ja)", japanese.displayName());
        assertEquals("Français (fr)", french.displayName());
    }

    @Test
    void preservesUserAuthoredContentInEveryLanguage() {
        assertEquals(
                "公告 1 已删除：서버 점검 안내",
                chinese.localize("1번 공지를 삭제했습니다: 서버 점검 안내")
        );
        assertEquals(
                "通知 1 を削除しました：서버 점검 안내",
                japanese.localize("1번 공지를 삭제했습니다: 서버 점검 안내")
        );
        assertEquals(
                "L’annonce 1 a été supprimée : 서버 점검 안내",
                french.localize("1번 공지를 삭제했습니다: 서버 점검 안내")
        );
    }

    @Test
    void unknownSystemMessagesUseLocalizedFallbacks() {
        assertFalse(chinese.localize("아직 번역되지 않은 메시지").matches(".*[가-힣].*"));
        assertFalse(japanese.localize("아직 번역되지 않은 메시지").matches(".*[가-힣].*"));
        assertFalse(french.localize("아직 번역되지 않은 메시지").matches(".*[가-힣].*"));
    }
}

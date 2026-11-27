# -*- coding: utf-8 -*-
from pathlib import Path
import re

translations = {
    "tr": {
        "sos_dialog_call_body_numbered": "Bu, %1$s (%2$s) ile telefon çeviricinizi açar; aramayı siz onaylarsınız. First72 sessiz arama yapmaz veya SMS göndermez.",
        "sos_dialog_call_title": "Çevirici açılsın mı?",
        "sos_screen_title": "Acil SOS",
        "sos_emergency_services": "Acil servisler",
        "sos_number_section_title": "Acil numara",
        "sos_country_label": "Arama ülkesi: %1$s",
        "sos_number_ready": "%1$s",
        "sos_number_source_verified_tr": "Türkiye için doğrulanmış kamu numarası (112). Uygulama diline bağlı değildir.",
        "sos_number_source_custom": "Bu cihazda kaydedilmiş özel numara.",
        "sos_number_missing": "Bu ülke için doğrulanmış numara yok. Ayarlar'da özel numara ekleyin.",
        "sos_no_auto_call": "First72 yalnızca çeviriciyi açar (ACTION_DIAL). Otomatik arama veya SMS yok.",
        "sos_needs_custom_title": "Özel numara gerekli",
        "sos_needs_custom_body": "First72'de yalnızca Türkiye için doğrulanmış acil numara (112) vardır. Diğer ülkeler için yerel acil numaranızı Ayarlar'a girin. Ülke numaraları uydurulmaz.",
        "sos_family_section_title": "Aile planı (bu cihaz)",
        "sos_family_section_subtitle": "Aile Acil Durum Planınızı yeniden kullanır — ayrı kişi deposu yok.",
        "sos_family_empty": "Henüz aile üyesi veya buluşma noktası yok. Aile Planı'nda ekleyin.",
        "sos_meeting_primary": "Birincil buluşma: %1$s",
        "sos_out_of_area": "Bölge dışı: %1$s · %2$s",
        "sos_open_family_plan": "Aile Planını aç",
        "sos_guides_section_title": "Hızlı rehberler",
        "sos_guides_section_subtitle": "Paket rehberlerden çevrimdışı ipuçları (Sırasında aşaması).",
        "sos_privacy_footnote": "Bu cihazda çevrimdışı. Konum yok. Otomatik arama veya SMS yok.",
        "emergency_country_turkey": "Türkiye",
        "emergency_country_other": "Diğer (özel numara)",
        "settings_emergency_country": "Acil ülke",
        "settings_emergency_country_sub": "SOS araması için — dilden ayrı",
        "settings_emergency_country_note": "Dil ve acil ülke birbirinden bağımsızdır. Yalnızca Türkiye doğrulanmış numara (112) içerir. Diğer ülkeler girdiğiniz özel numarayı gerektirir.",
        "settings_custom_emergency_number": "Özel acil numara",
        "settings_custom_emergency_number_help": "İsteğe bağlı. Ülke Diğer ise zorunlu. Yalnızca rakamlar ve + * #.",
        "settings_save_emergency_number": "Acil numarayı kaydet",
    },
    "es": {
        "sos_dialog_call_body_numbered": "Esto abre el marcador con %1$s (%2$s) para que confirme la llamada. First72 no hará una llamada silenciosa ni enviará SMS.",
        "sos_dialog_call_title": "¿Abrir marcador?",
        "sos_screen_title": "SOS de emergencia",
        "sos_emergency_services": "Servicios de emergencia",
        "sos_number_section_title": "Número de emergencia",
        "sos_country_label": "País para marcar: %1$s",
        "sos_number_ready": "%1$s",
        "sos_number_source_verified_tr": "Número público verificado para Türkiye (112). No está ligado al idioma de la app.",
        "sos_number_source_custom": "Número personalizado guardado en este dispositivo.",
        "sos_number_missing": "No hay número verificado para este país. Añada un número personalizado en Ajustes.",
        "sos_no_auto_call": "First72 solo abre el marcador (ACTION_DIAL). Nunca llama ni envía SMS automáticamente.",
        "sos_needs_custom_title": "Se necesita un número personalizado",
        "sos_needs_custom_body": "Solo Türkiye tiene un número de emergencia verificado (112) en First72. Para otros países, introduzca su número local en Ajustes. No inventamos números por país.",
        "sos_family_section_title": "Plan familiar (este dispositivo)",
        "sos_family_section_subtitle": "Reutiliza su Plan familiar de emergencia — sin otra agenda.",
        "sos_family_empty": "Aún no hay miembros ni puntos de reunión. Añádalos en el Plan familiar.",
        "sos_meeting_primary": "Reunión principal: %1$s",
        "sos_out_of_area": "Fuera de zona: %1$s · %2$s",
        "sos_open_family_plan": "Abrir plan familiar",
        "sos_guides_section_title": "Guías rápidas",
        "sos_guides_section_subtitle": "Consejos sin conexión de las guías incluidas (fase Durante).",
        "sos_privacy_footnote": "Sin conexión en este dispositivo. Sin ubicación. Sin llamadas ni SMS automáticos.",
        "emergency_country_turkey": "Türkiye",
        "emergency_country_other": "Otro (número personalizado)",
        "settings_emergency_country": "País de emergencia",
        "settings_emergency_country_sub": "Para marcar SOS — separado del idioma",
        "settings_emergency_country_note": "El idioma y el país de emergencia son independientes. Solo Türkiye incluye un número verificado (112). Otros países requieren un número personalizado.",
        "settings_custom_emergency_number": "Número de emergencia personalizado",
        "settings_custom_emergency_number_help": "Opcional. Obligatorio si el país es Otro. Solo dígitos y + * #.",
        "settings_save_emergency_number": "Guardar número de emergencia",
    },
    "fr": {
        "sos_dialog_call_body_numbered": "Cela ouvre le composeur avec %1$s (%2$s) pour que vous confirmiez l\\'appel. First72 ne passera pas d\\'appel silencieux ni n\\'enverra de SMS.",
        "sos_dialog_call_title": "Ouvrir le composeur ?",
        "sos_screen_title": "SOS d\\'urgence",
        "sos_emergency_services": "Services d\\'urgence",
        "sos_number_section_title": "Numéro d\\'urgence",
        "sos_country_label": "Pays pour l\\'appel : %1$s",
        "sos_number_ready": "%1$s",
        "sos_number_source_verified_tr": "Numéro public vérifié pour la Türkiye (112). Indépendant de la langue de l\\'appli.",
        "sos_number_source_custom": "Numéro personnalisé enregistré sur cet appareil.",
        "sos_number_missing": "Aucun numéro vérifié pour ce pays. Ajoutez un numéro personnalisé dans les Paramètres.",
        "sos_no_auto_call": "First72 ouvre uniquement le composeur (ACTION_DIAL). Pas d\\'appel ni de SMS automatiques.",
        "sos_needs_custom_title": "Numéro personnalisé requis",
        "sos_needs_custom_body": "Seule la Türkiye a un numéro d\\'urgence vérifié (112) dans First72. Pour les autres pays, saisissez votre numéro local dans les Paramètres. Nous n\\'inventons pas de numéros.",
        "sos_family_section_title": "Plan familial (cet appareil)",
        "sos_family_section_subtitle": "Réutilise votre plan familial d\\'urgence — pas de carnet séparé.",
        "sos_family_empty": "Pas encore de membres ni de points de rendez-vous. Ajoutez-les dans le plan familial.",
        "sos_meeting_primary": "Rendez-vous principal : %1$s",
        "sos_out_of_area": "Hors zone : %1$s · %2$s",
        "sos_open_family_plan": "Ouvrir le plan familial",
        "sos_guides_section_title": "Guides rapides",
        "sos_guides_section_subtitle": "Conseils hors ligne issus des guides inclus (phase Pendant).",
        "sos_privacy_footnote": "Hors ligne sur cet appareil. Pas de position. Pas d\\'appels ni SMS automatiques.",
        "emergency_country_turkey": "Türkiye",
        "emergency_country_other": "Autre (numéro personnalisé)",
        "settings_emergency_country": "Pays d\\'urgence",
        "settings_emergency_country_sub": "Pour le SOS — distinct de la langue",
        "settings_emergency_country_note": "La langue et le pays d\\'urgence sont indépendants. Seule la Türkiye inclut un numéro vérifié (112). Les autres pays exigent un numéro personnalisé.",
        "settings_custom_emergency_number": "Numéro d\\'urgence personnalisé",
        "settings_custom_emergency_number_help": "Facultatif. Obligatoire si le pays est Autre. Chiffres et + * # uniquement.",
        "settings_save_emergency_number": "Enregistrer le numéro d\\'urgence",
    },
    "de": {
        "sos_dialog_call_body_numbered": "Dies öffnet die Wählhilfe mit %1$s (%2$s), damit Sie den Anruf bestätigen. First72 tätigt keinen stillen Anruf und sendet keine SMS.",
        "sos_dialog_call_title": "Wählhilfe öffnen?",
        "sos_screen_title": "Notfall-SOS",
        "sos_emergency_services": "Notfalldienste",
        "sos_number_section_title": "Notrufnummer",
        "sos_country_label": "Land zum Wählen: %1$s",
        "sos_number_ready": "%1$s",
        "sos_number_source_verified_tr": "Verifizierte öffentliche Nummer für Türkiye (112). Unabhängig von der App-Sprache.",
        "sos_number_source_custom": "Benutzerdefinierte Nummer auf diesem Gerät gespeichert.",
        "sos_number_missing": "Keine verifizierte Nummer für dieses Land. Fügen Sie in den Einstellungen eine eigene Nummer hinzu.",
        "sos_no_auto_call": "First72 öffnet nur die Wählhilfe (ACTION_DIAL). Keine automatischen Anrufe oder SMS.",
        "sos_needs_custom_title": "Eigene Nummer erforderlich",
        "sos_needs_custom_body": "Nur Türkiye hat in First72 eine verifizierte Notrufnummer (112). Für andere Länder geben Sie Ihre lokale Nummer in den Einstellungen ein. Wir erfinden keine Ländernummern.",
        "sos_family_section_title": "Familienplan (dieses Gerät)",
        "sos_family_section_subtitle": "Nutzt Ihren Familien-Notfallplan — kein separates Adressbuch.",
        "sos_family_empty": "Noch keine Mitglieder oder Treffpunkte. Fügen Sie sie im Familienplan hinzu.",
        "sos_meeting_primary": "Primärer Treffpunkt: %1$s",
        "sos_out_of_area": "Außerhalb: %1$s · %2$s",
        "sos_open_family_plan": "Familienplan öffnen",
        "sos_guides_section_title": "Schnellguides",
        "sos_guides_section_subtitle": "Offline-Tipps aus gebündelten Guides (Phase Während).",
        "sos_privacy_footnote": "Offline auf diesem Gerät. Kein Standort. Keine automatischen Anrufe oder SMS.",
        "emergency_country_turkey": "Türkiye",
        "emergency_country_other": "Andere (eigene Nummer)",
        "settings_emergency_country": "Notfallland",
        "settings_emergency_country_sub": "Für SOS-Wählen — getrennt von der Sprache",
        "settings_emergency_country_note": "Sprache und Notfallland sind unabhängig. Nur Türkiye enthält eine verifizierte Nummer (112). Andere Länder erfordern eine eigene Nummer.",
        "settings_custom_emergency_number": "Eigene Notrufnummer",
        "settings_custom_emergency_number_help": "Optional. Pflicht, wenn Land Andere ist. Nur Ziffern und + * #.",
        "settings_save_emergency_number": "Notrufnummer speichern",
    },
    "ar": {
        "sos_dialog_call_body_numbered": "يفتح هذا تطبيق الاتصال مع %1$s (%2$s) لتأكيد المكالمة. لن يُجري First72 مكالمة صامتة ولن يرسل رسائل SMS.",
        "sos_dialog_call_title": "فتح تطبيق الاتصال؟",
        "sos_screen_title": "طوارئ SOS",
        "sos_emergency_services": "خدمات الطوارئ",
        "sos_number_section_title": "رقم الطوارئ",
        "sos_country_label": "بلد الاتصال: %1$s",
        "sos_number_ready": "%1$s",
        "sos_number_source_verified_tr": "رقم عام موثّق لتركيا (112). غير مرتبط بلغة التطبيق.",
        "sos_number_source_custom": "رقم مخصص محفوظ على هذا الجهاز.",
        "sos_number_missing": "لا يوجد رقم موثّق لهذا البلد. أضف رقمًا مخصصًا في الإعدادات.",
        "sos_no_auto_call": "يفتح First72 تطبيق الاتصال فقط (ACTION_DIAL). لا مكالمات أو رسائل تلقائية.",
        "sos_needs_custom_title": "يلزم رقم مخصص",
        "sos_needs_custom_body": "تركيا فقط لديها رقم طوارئ موثّق (112) في First72. للبلدان الأخرى أدخل رقمك المحلي في الإعدادات. لا نخترع أرقام الدول.",
        "sos_family_section_title": "خطة الأسرة (هذا الجهاز)",
        "sos_family_section_subtitle": "يعيد استخدام خطة طوارئ الأسرة — بدون دفتر جهات منفصل.",
        "sos_family_empty": "لا أعضاء أو نقاط لقاء بعد. أضفهم في خطة الأسرة.",
        "sos_meeting_primary": "نقطة اللقاء الرئيسية: %1$s",
        "sos_out_of_area": "خارج المنطقة: %1$s · %2$s",
        "sos_open_family_plan": "فتح خطة الأسرة",
        "sos_guides_section_title": "أدلة سريعة",
        "sos_guides_section_subtitle": "نصائح دون اتصال من الأدلة المضمّنة (مرحلة أثناء).",
        "sos_privacy_footnote": "دون اتصال على هذا الجهاز. بلا موقع. بلا مكالمات أو رسائل تلقائية.",
        "emergency_country_turkey": "تركيا",
        "emergency_country_other": "أخرى (رقم مخصص)",
        "settings_emergency_country": "بلد الطوارئ",
        "settings_emergency_country_sub": "لاتصال SOS — منفصل عن اللغة",
        "settings_emergency_country_note": "اللغة وبلد الطوارئ مستقلان. تركيا فقط تتضمن رقمًا موثّقًا (112). البلدان الأخرى تتطلب رقمًا مخصصًا تدخله.",
        "settings_custom_emergency_number": "رقم طوارئ مخصص",
        "settings_custom_emergency_number_help": "اختياري. مطلوب عندما يكون البلد أخرى. أرقام و + * # فقط.",
        "settings_save_emergency_number": "حفظ رقم الطوارئ",
    },
}

remove_keys = {
    "sos_allow",
    "sos_coords_format",
    "sos_dialog_call_body",
    "sos_dialog_location_body",
    "sos_dialog_location_title",
    "sos_location_tap_allow",
    "sos_location_unavailable",
    "sos_permission_denied",
    "sos_permission_needed_coords",
    "sos_search_placeholder",
    "sos_waiting_fix",
    "sos_your_area",
}


def esc_xml(s: str) -> str:
    return s.replace("&", "&amp;")


root = Path("app/src/main/res")
for lang, mapping in translations.items():
    path = root / f"values-{lang}" / "strings.xml"
    text = path.read_text(encoding="utf-8")
    for key in remove_keys:
        text = re.sub(
            rf"\s*<string name=\"{key}\">.*?</string>\s*\n",
            "\n",
            text,
            flags=re.DOTALL,
        )
    block = []
    for key, value in mapping.items():
        pattern = rf'<string name="{key}">.*?</string>'
        replacement = f'<string name="{key}">{esc_xml(value)}</string>'
        if re.search(pattern, text, flags=re.DOTALL):
            text = re.sub(pattern, replacement, text, flags=re.DOTALL)
        else:
            block.append(f"    {replacement}")
    if block:
        insert = "\n".join(block) + "\n"
        marker = '<string name="theme_light">'
        if marker in text:
            text = text.replace(marker, insert + "    " + marker)
        else:
            text = text.replace("</resources>", insert + "</resources>")
    path.write_text(text, encoding="utf-8")
    print(lang, "updated", "new=", len(block))

print("done")

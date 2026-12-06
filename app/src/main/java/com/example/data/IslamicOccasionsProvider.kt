package com.example.data

import com.example.model.CalendarPreferences
import com.example.model.GregorianDate
import com.example.model.HijriDate
import com.example.model.IslamicOccasionTemplate
import com.example.model.OccasionCategory
import com.example.model.ResolvedOccasion

/**
 * Curated catalog of authentic Islamic occasions and key dates across the Hijri year.
 */
object IslamicOccasionsProvider {

    val allTemplates: List<IslamicOccasionTemplate> = listOf(
        IslamicOccasionTemplate(
            id = "new_year",
            hijriMonth = 1,
            hijriDay = 1,
            title = "رأس السنة الهجرية",
            shortTitle = "السنة الهجرية",
            description = "بداية العام الهجري الجديد وأول أيام شهر محرم الحرام، ذكرى الهجرة النبوية الشريفة من مكة المكرمة إلى المدينة المنورة.",
            category = OccasionCategory.SACRED
        ),
        IslamicOccasionTemplate(
            id = "tasua",
            hijriMonth = 1,
            hijriDay = 9,
            title = "يوم تاسوعاء",
            shortTitle = "تاسوعاء",
            description = "اليوم التاسع من شهر محرم، يُستحب صيامه مع يوم عاشوراء اقتداءً بسنة النبي صلى الله عليه وسلم.",
            category = OccasionCategory.GENERAL
        ),
        IslamicOccasionTemplate(
            id = "ashura",
            hijriMonth = 1,
            hijriDay = 10,
            title = "يوم عاشوراء",
            shortTitle = "عاشوراء",
            description = "اليوم العاشر من محرم، اليوم الذي نجّى الله فيه نبيه موسى عليه السلام، وصيامه يكفّر ذنوب السنة الماضية.",
            category = OccasionCategory.GENERAL
        ),
        IslamicOccasionTemplate(
            id = "mawlid",
            hijriMonth = 3,
            hijriDay = 12,
            title = "ذكرى المولد النبوي الشريف",
            shortTitle = "المولد النبوي",
            description = "ذكرى مولد خاتم الأنبياء والمرسلين سيدنا محمد صلى الله عليه وسلم في الثاني عشر من ربيع الأول.",
            category = OccasionCategory.GENERAL
        ),
        IslamicOccasionTemplate(
            id = "rajab_start",
            hijriMonth = 7,
            hijriDay = 1,
            title = "غرة شهر رجب الحرام",
            shortTitle = "بداية رجب",
            description = "أول أيام شهر رجب الفرد، أحد الأشهر الحرم الأربعة التي عظّمها الله تعالى ونهى فيها عن الظلم.",
            category = OccasionCategory.SACRED
        ),
        IslamicOccasionTemplate(
            id = "isra_miraj",
            hijriMonth = 7,
            hijriDay = 27,
            title = "ذكرى الإسراء والمعراج",
            shortTitle = "الإسراء والمعراج",
            description = "ذكرى رحلة الإسراء من المسجد الحرام إلى المسجد الأقصى والمعراج إلى السماوات العلى حيث فُرضت الصلوات الخمس.",
            category = OccasionCategory.GENERAL
        ),
        IslamicOccasionTemplate(
            id = "mid_shaban",
            hijriMonth = 8,
            hijriDay = 15,
            title = "النصف من شعبان",
            shortTitle = "نصف شعبان",
            description = "اليوم الخامس عشر من شهر شعبان وأوسط الأيام البيض، يسبق شهر رمضان المبارك بأسبوعين.",
            category = OccasionCategory.GENERAL
        ),
        IslamicOccasionTemplate(
            id = "ramadan_start",
            hijriMonth = 9,
            hijriDay = 1,
            title = "غرة شهر رمضان المبارك",
            shortTitle = "أول رمضان",
            description = "بداية شهر الصيام والقيام والقرآن، تُفتح فيه أبواب الجنة وتُغلق أبواب النار وتُضاعف فيه الحسنات.",
            category = OccasionCategory.RAMADAN
        ),
        IslamicOccasionTemplate(
            id = "badr",
            hijriMonth = 9,
            hijriDay = 17,
            title = "ذكرى غزوة بدر الكبرى",
            shortTitle = "غزوة بدر",
            description = "يوم الفرقان في السابع عشر من رمضان السنة الثانية للهجرة، أول نصر عظيم في التاريخ الإسلامي.",
            category = OccasionCategory.RAMADAN
        ),
        IslamicOccasionTemplate(
            id = "last_ten_ramadan",
            hijriMonth = 9,
            hijriDay = 21,
            title = "بداية العشر الأواخر من رمضان",
            shortTitle = "العشر الأواخر",
            description = "أفضل ليالي الشهر الكريم، يُستحب فيها الاعتكاف والإكثار من الذكر والدعاء وتحري ليلة القدر.",
            category = OccasionCategory.RAMADAN
        ),
        IslamicOccasionTemplate(
            id = "laylat_alqadr",
            hijriMonth = 9,
            hijriDay = 27,
            title = "ليلة السابع والعشرين (تحري ليلة القدر)",
            shortTitle = "ليلة القدر",
            description = "من أرجى ليالي الوتر التي تُلتمس فيها ليلة القدر التي هي خير من ألف شهر.",
            category = OccasionCategory.RAMADAN
        ),
        IslamicOccasionTemplate(
            id = "eid_fitr",
            hijriMonth = 10,
            hijriDay = 1,
            title = "عيد الفطر المبارك",
            shortTitle = "عيد الفطر",
            description = "أول أيام عيد الفطر السعيد بعد إتمام صيام شهر رمضان المبارك، يُستهل بزكاة الفطر وصلاة العيد وصلة الأرحام.",
            category = OccasionCategory.EID,
            durationDays = 3
        ),
        IslamicOccasionTemplate(
            id = "dhul_qadah_start",
            hijriMonth = 11,
            hijriDay = 1,
            title = "غرة شهر ذي القعدة الحرام",
            shortTitle = "ذو القعدة",
            description = "بداية الأشهر الحرم الثلاثة المتوالية (ذو القعدة، ذو الحجة، محرم) ومن أشهر الحج المعلومات.",
            category = OccasionCategory.SACRED
        ),
        IslamicOccasionTemplate(
            id = "dhul_hijjah_start",
            hijriMonth = 12,
            hijriDay = 1,
            title = "بداية عشر ذي الحجة",
            shortTitle = "عشر ذي الحجة",
            description = "أول أيام العشر المباركة من ذي الحجة، أعظم أيام الدنيا التي يُحب الله فيها العمل الصالح.",
            category = OccasionCategory.SACRED
        ),
        IslamicOccasionTemplate(
            id = "tarwiyah",
            hijriMonth = 12,
            hijriDay = 8,
            title = "يوم التروية",
            shortTitle = "يوم التروية",
            description = "بداية مناسك الحج حيث يتوجه الحجاج إلى منى ملبّين استعداداً للوقوف بعرفة.",
            category = OccasionCategory.SACRED
        ),
        IslamicOccasionTemplate(
            id = "arafah",
            hijriMonth = 12,
            hijriDay = 9,
            title = "يوم عرفة",
            shortTitle = "يوم عرفة",
            description = "أعظم أركان الحج، ويُستحب لغير الحاج صيامه إذ يكفّر ذنوب السنة الماضية والباقية، وهو يوم العتق من النار.",
            category = OccasionCategory.EID
        ),
        IslamicOccasionTemplate(
            id = "eid_adha",
            hijriMonth = 12,
            hijriDay = 10,
            title = "عيد الأضحى المبارك",
            shortTitle = "عيد الأضحى",
            description = "يوم النحر وأعظم أيام العام، يُقام فيه صلاة العيد وذبح الأضاحي وتبادل التهاني وصلة الأرحام.",
            category = OccasionCategory.EID,
            durationDays = 4
        )
    )

    fun occasionsFor(date: HijriDate): List<IslamicOccasionTemplate> {
        return allTemplates.filter { tmpl ->
            tmpl.hijriMonth == date.month &&
                date.day >= tmpl.hijriDay &&
                date.day < tmpl.hijriDay + tmpl.durationDays
        }
    }

    fun resolveForYear(
        hijriYear: Int,
        todayGregorian: GregorianDate,
        prefs: CalendarPreferences
    ): List<ResolvedOccasion> {
        val todayEpoch = HijriCalendarEngine.toEpochDay(todayGregorian)
        return allTemplates.map { tmpl ->
            val hDate = HijriDate(hijriYear, tmpl.hijriMonth, tmpl.hijriDay)
            val gDate = HijriCalendarEngine.hijriToGregorian(
                hDate,
                prefs.calculationMethod,
                prefs.hijriAdjustmentDays
            )
            val epoch = HijriCalendarEngine.toEpochDay(gDate)
            ResolvedOccasion(
                template = tmpl,
                hijriDate = hDate,
                gregorianDate = gDate,
                dayOfWeek = HijriCalendarEngine.dayOfWeek(epoch),
                epochDay = epoch,
                daysFromToday = epoch - todayEpoch
            )
        }.sortedBy { it.epochDay }
    }

    /** Finds the nearest upcoming occasion (including today) across the current and next Hijri year. */
    fun findNextUpcoming(
        todayGregorian: GregorianDate,
        prefs: CalendarPreferences
    ): ResolvedOccasion? {
        val todayHijri = HijriCalendarEngine.gregorianToHijri(
            todayGregorian,
            prefs.calculationMethod,
            prefs.hijriAdjustmentDays
        )
        val candidates = resolveForYear(todayHijri.year, todayGregorian, prefs) +
            resolveForYear(todayHijri.year + 1, todayGregorian, prefs)
        return candidates.firstOrNull { it.daysFromToday >= 0 }
    }
}

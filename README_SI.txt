My Work Card — Android starter project (Prototype 0.1)

මෙය ආරම්භක Android Studio project එකකි. APK එකක් දැනටමත් compile කර නැත.

ඇතුළත්:
- Card photo එක Gallery එකෙන් තෝරා preview කිරීම
- Work Calendar screen
- Israel Holidays screen (holiday names only; exact dates need a verified year-based calendar source)
- Monthly report placeholder
- Sinhala / English / Hebrew භාෂා සැලැස්ම

Android Studio හි Open කර Gradle sync කර Run කරන්න.

වැදගත්:
1. OCR මගින් අතින් ලියූ පැමිණීම/පිටවීමේ වේලාවන් කියවීම තවම සම්බන්ධ කර නැත.
2. වෙනස් manpower card ආකෘති හඳුනාගෙන මුල් මුද්‍රිත layout එක රැකෙන හිස් editable card එකක් සෑදීම තවම සංවර්ධනය කළ යුතුය.
3. Calendar entries, local database, multilingual UI, holiday dates, PDF export සහ APK signing ඉදිරි අදියරවලදී එකතු කළ යුතුය.

Prototype 0.2 update:
- Calendar දින තට්ටු කර වැඩ කළ දිනයක් ලෙස mark/unmark කළ හැක.
- Mark කළ දින SharedPreferences හරහා phone එකේ save වේ.
- මාසික report එකේ මේ මාසයේ mark කළ දින ගණන පෙන්වයි.

තවම නොමැති:
- Card OCR / automatic handwritten time reading
- Uploaded card image layout එකෙන් editable blank card template එකක් නිර්මාණය කිරීම
- සත්‍යාපිත Israel holiday date feed
- Work hours, overtime, salary settings
- සම්පූර්ණ Sinhala/English/Hebrew language switching

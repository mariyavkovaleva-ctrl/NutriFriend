/** База продуктов и расчёты калорий/БЖУ (порт из Android-версии). */

export const MEALS = [
  { id: 'breakfast', title: 'Завтрак', emoji: '🌅' },
  { id: 'lunch', title: 'Обед', emoji: '🍽️' },
  { id: 'dinner', title: 'Ужин', emoji: '🌙' },
  { id: 'snack', title: 'Перекус', emoji: '🍎' },
];

export const GENDERS = [
  { id: 'female', title: 'Женский' },
  { id: 'male', title: 'Мужской' },
];

export const ACTIVITIES = [
  { id: 'sedentary', title: 'Минимальная', factor: 1.2, desc: 'Сидячий образ жизни' },
  { id: 'light', title: 'Лёгкая', factor: 1.375, desc: '1–3 тренировки в неделю' },
  { id: 'moderate', title: 'Средняя', factor: 1.55, desc: '3–5 тренировок в неделю' },
  { id: 'high', title: 'Высокая', factor: 1.725, desc: '6–7 тренировок в неделю' },
  { id: 'extreme', title: 'Экстремальная', factor: 1.9, desc: 'Тяжёлый физический труд' },
];

export const GOALS = [
  { id: 'lose', title: 'Похудение', delta: -0.2, emoji: '🔻' },
  { id: 'maintain', title: 'Поддержание', delta: 0, emoji: '⚖️' },
  { id: 'gain', title: 'Набор массы', delta: 0.15, emoji: '🔺' },
];

export const FORMULAS = [
  { id: 'mifflin', title: 'Mifflin–St Jeor' },
  { id: 'harris', title: 'Harris–Benedict' },
];

export const THEMES = [
  { id: 'system', title: 'Как в системе' },
  { id: 'light', title: 'Светлая' },
  { id: 'dark', title: 'Тёмная' },
];

export const FOOD_DB = [
  ['Куриная грудка (отварная)', 'Мясо и птица', 165, 31, 3.6, 0],
  ['Куриное бедро', 'Мясо и птица', 209, 26, 11, 0],
  ['Индейка (филе)', 'Мясо и птица', 135, 30, 1, 0],
  ['Говядина (постная)', 'Мясо и птица', 187, 26, 9, 0],
  ['Свинина (нежирная)', 'Мясо и птица', 242, 27, 14, 0],
  ['Лосось', 'Рыба', 208, 20, 13, 0],
  ['Тунец (консерв. в воде)', 'Рыба', 116, 26, 1, 0],
  ['Треска', 'Рыба', 82, 18, 0.7, 0],
  ['Яйцо куриное', 'Яйца и молочное', 157, 12.7, 11.5, 0.7],
  ['Творог 5%', 'Яйца и молочное', 121, 17, 5, 3],
  ['Греческий йогурт', 'Яйца и молочное', 97, 9, 5, 4],
  ['Гречка (варёная)', 'Крупы и гарниры', 92, 3.4, 0.6, 19],
  ['Рис белый (варёный)', 'Крупы и гарниры', 116, 2.2, 0.5, 25],
  ['Овсянка (на воде)', 'Крупы и гарниры', 88, 3, 1.7, 15],
  ['Макароны (варёные)', 'Крупы и гарниры', 131, 5, 1.1, 25],
  ['Картофель отварной', 'Крупы и гарниры', 82, 2, 0.4, 17],
  ['Хлеб белый', 'Хлеб и выпечка', 265, 8, 3.2, 49],
  ['Хлеб цельнозерновой', 'Хлеб и выпечка', 247, 13, 3.4, 41],
  ['Огурец', 'Овощи', 15, 0.7, 0.1, 3.6],
  ['Помидор', 'Овощи', 18, 0.9, 0.2, 3.9],
  ['Брокколи', 'Овощи', 34, 2.8, 0.4, 7],
  ['Авокадо', 'Овощи', 160, 2, 15, 9],
  ['Яблоко', 'Фрукты', 52, 0.3, 0.2, 14],
  ['Банан', 'Фрукты', 89, 1.1, 0.3, 23],
  ['Миндаль', 'Орехи', 579, 21, 50, 22],
  ['Тёмный шоколад 70%', 'Снеки', 546, 7.8, 31, 46],
  ['Кофе чёрный', 'Напитки', 2, 0.1, 0, 0],
  ['Масло оливковое', 'Масла', 884, 0, 100, 0],
  ['Фасоль (варёная)', 'Бобовые', 123, 8.7, 0.5, 22],
].map(([name, category, kcal, protein, fat, carbs], i) => ({
  id: `db_${i}`,
  name,
  category,
  kcal,
  protein,
  fat,
  carbs,
}));

export function defaultProfile() {
  return {
    name: '',
    gender: 'female',
    age: 30,
    heightCm: 170,
    weightKg: 70,
    activity: 'moderate',
    goal: 'maintain',
    formula: 'mifflin',
    customCalorieGoal: null,
    proteinPercent: 30,
    fatPercent: 30,
    carbsPercent: 40,
  };
}

export function defaultSettings() {
  return {
    agreementAccepted: false,
    onboardingDone: false,
    themeMode: 'system',
    showMacros: true,
    waterReminder: false,
    dailyWaterGoalMl: 2000,
  };
}

export function bmr(profile) {
  const w = profile.weightKg;
  const h = profile.heightCm;
  const a = profile.age;
  if (profile.formula === 'harris') {
    return profile.gender === 'male'
      ? 88.362 + 13.397 * w + 4.799 * h - 5.677 * a
      : 447.593 + 9.247 * w + 3.098 * h - 4.330 * a;
  }
  const s = profile.gender === 'male' ? 5 : -161;
  return 10 * w + 6.25 * h - 5 * a + s;
}

export function tdee(profile) {
  const act = ACTIVITIES.find((a) => a.id === profile.activity) || ACTIVITIES[2];
  return bmr(profile) * act.factor;
}

export function targets(profile) {
  const goal = GOALS.find((g) => g.id === profile.goal) || GOALS[1];
  const bmrVal = bmr(profile);
  const tdeeVal = tdee(profile);
  const autoGoal = tdeeVal * (1 + goal.delta);
  const kcal = Math.max(1000, profile.customCalorieGoal ?? Math.round(autoGoal));
  return {
    kcal,
    protein: Math.round((kcal * profile.proteinPercent) / 100 / 4),
    fat: Math.round((kcal * profile.fatPercent) / 100 / 9),
    carbs: Math.round((kcal * profile.carbsPercent) / 100 / 4),
    bmr: Math.round(bmrVal),
    tdee: Math.round(tdeeVal),
  };
}

export function dayTotals(entries) {
  return entries.reduce(
    (acc, e) => ({
      kcal: acc.kcal + e.kcal,
      protein: acc.protein + e.protein,
      fat: acc.fat + e.fat,
      carbs: acc.carbs + e.carbs,
    }),
    { kcal: 0, protein: 0, fat: 0, carbs: 0 }
  );
}

export function advice(totals, t) {
  const left = t.kcal - totals.kcal;
  const proteinLeft = t.protein - totals.protein;
  if (left < -100) {
    return `Вы превысили дневную норму на ${Math.round(-left)} ккал. Завтра лучше выбрать более лёгкие блюда 🙂`;
  }
  if (left <= 150) return 'Отличный баланс! Вы почти в цели по калориям на сегодня.';
  if (proteinLeft > 25) {
    return `Осталось ${Math.round(left)} ккал. Недобор белка (~${Math.round(proteinLeft)} г) — хороший вариант: творог, курица или рыба.`;
  }
  return `Осталось ${Math.round(left)} ккал до нормы. Есть место для полноценного приёма пищи.`;
}

export function epochDay(date = new Date()) {
  return Math.floor(Date.UTC(date.getFullYear(), date.getMonth(), date.getDate()) / 86400000);
}

export function formatDayLabel(epoch) {
  const today = epochDay();
  if (epoch === today) return 'Сегодня';
  if (epoch === today - 1) return 'Вчера';
  if (epoch === today + 1) return 'Завтра';
  const d = new Date(epoch * 86400000);
  return d.toLocaleDateString('ru-RU', { day: 'numeric', month: 'long' });
}

<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Расписание врача — Июль 2026</title>
    <style>
        body { font-family: Arial, sans-serif; background-color: #f4f6f9; margin: 0; padding: 20px; }
        .container { max-width: 1000px; margin: 0 auto; background: #fff; padding: 20px; border-radius: 8px; box-shadow: 0 2px 5px rgba(0,0,0,0.1); }
        h1 { text-align: center; color: #333; }

        .calendar-grid { display: grid; grid-template-columns: repeat(7, 1fr); gap: 10px; margin-top: 20px; }
        .calendar-header { font-weight: bold; text-align: center; background: #e0e0e0; padding: 10px; border-radius: 4px; }

        .day-card { border: 1px solid #ddd; border-radius: 4px; padding: 10px; min-height: 100px; background: #fff; transition: 0.2s; }
        .day-card:hover { box-shadow: 0 2px 8px rgba(0,0,0,0.15); cursor: pointer; }
        .day-number { font-weight: bold; font-size: 16px; margin-bottom: 5px; color: #555; }

        .current-day { background-color: #fff9c4; border: 2px solid #fbc02d; }
        .patient-count { font-size: 12px; color: #777; margin-bottom: 8px; font-style: italic; }

        .patient-mini { font-size: 11px; padding: 2px 4px; margin-bottom: 3px; border-radius: 3px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
        .primary { background-color: #e3f2fd; color: #0d47a1; border-left: 3px solid #1e88e5; }
        .secondary { background-color: #e8f5e9; color: #1b5e20; border-left: 3px solid #4caf50; }
    </style>
</head>
<body>

<div class="container">
    <h1>Расписание приема врача на Июль 2026</h1>
    <p style="text-align: center; color: #666;">Текущий день выделен жёлтым цветом</p>

    <div class="calendar-grid">
        <div class="calendar-header">Пн</div>
        <div class="calendar-header">Вт</div>
        <div class="calendar-header">Ср</div>
        <div class="calendar-header">Чт</div>
        <div class="calendar-header">Пт</div>
        <div class="calendar-header">Сб</div>
        <div class="calendar-header">Вс</div>

        <#list 1..totalDays as day>
            <#assign isCurrent = (day == currentDay)>
            <#assign patients = dailyAppointments[day?string]![]>

            <div class="day-card ${isCurrent?string('current-day', '')}" onclick="location.href='/day?date=${day}'">
                <div class="day-number">${day}</div>
                <div class="patient-count">Записей: ${patients?size}</div>

                <#list patients as p>
                    <div class="patient-mini ${p.type.name()?lower_case}">
                        <strong>${p.time}</strong> ${p.fullName}
                    </div>
                </#list>
            </div>
        </#list>
    </div>
</div>

</body>
</html>
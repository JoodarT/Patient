<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Перенос записи</title>
    <style>
        * { box-sizing: border-box; }
        body { font-family: Arial, sans-serif; background-color: #f4f6f9; margin: 0; padding: 20px; }
        .container { max-width: 500px; margin: 0 auto; background: #fff; padding: 20px; border-radius: 8px; box-shadow: 0 2px 5px rgba(0,0,0,0.1); }
        h1 { color: #333; font-size: 20px; }
        .patient-info { background-color: #f8f9fa; padding: 15px; border-radius: 4px; margin-bottom: 20px; border-left: 4px solid #1e88e5; }
        .form-group { margin-bottom: 15px; }
        label { display: block; margin-bottom: 5px; font-weight: bold; color: #555; }
        input[type="number"], input[type="time"] { width: 100%; padding: 10px; border: 1px solid #ddd; border-radius: 4px; font-size: 14px; }
        .btn-submit { background-color: #2196f3; color: white; padding: 10px 15px; border: none; border-radius: 4px; cursor: pointer; font-size: 16px; width: 100%; }
        .btn-submit:hover { background-color: #1e88e5; }
        .back-link { display: inline-block; margin-bottom: 20px; color: #1e88e5; text-decoration: none; }
    </style>
</head>
<body>

<div class="container">
    <a href="/day?date=${patient.dayOfMonth}" class="back-link">&larr; Назад к списку дня</a>
    <h1>Перенос записи</h1>

    <div class="patient-info">
        <strong>Пациент:</strong> ${patient.fullName}<br>
        <strong>Текущее время:</strong> ${patient.dayOfMonth} июля в ${patient.time}
    </div>

    <form action="/move" method="POST">
        <input type="hidden" name="id" value="${patient.id}">
        <input type="hidden" name="oldDay" value="${patient.dayOfMonth}">

        <div class="form-group">
            <label for="day">Новый день июля (1-31):</label>
            <input type="number" id="day" name="day" min="1" max="31" value="${patient.dayOfMonth}" required>
        </div>

        <div class="form-group">
            <label for="time">Новое время:</label>
            <input type="time" id="time" name="time" value="${patient.time}" required>
        </div>

        <button type="submit" class="btn-submit">Подтвердить перенос</button>
    </form>
</div>

</body>
</html>
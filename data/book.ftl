<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Запись пациента на ${day} июля</title>
    <style>
        * { box-sizing: border-box; }
        body { font-family: Arial, sans-serif; background-color: #f4f6f9; margin: 0; padding: 20px; }
        .container { max-width: 600px; margin: 0 auto; background: #fff; padding: 20px; border-radius: 8px; box-shadow: 0 2px 5px rgba(0,0,0,0.1); }
        h1 { color: #333; }
        .form-group { margin-bottom: 15px; }
        label { display: block; margin-bottom: 5px; font-weight: bold; color: #555; }
        input[type="text"], input[type="time"], select, textarea { width: 100%; padding: 10px; border: 1px solid #ddd; border-radius: 4px; font-size: 14px; }
        textarea { resize: vertical; height: 100px; }
        .btn-submit { background-color: #4caf50; color: white; padding: 10px 15px; border: none; border-radius: 4px; cursor: pointer; font-size: 16px; width: 100%; }
        .btn-submit:hover { background-color: #43a047; }
        .back-link { display: inline-block; margin-bottom: 20px; color: #1e88e5; text-decoration: none; }
        .back-link:hover { text-decoration: underline; }
    </style>
</head>
<body>

<div class="container">
    <a href="/day?date=${day}" class="back-link">&larr; Назад к списку дня</a>
    <h1>Запись на ${day} июля 2026</h1>

    <form action="/book" method="POST">
        <input type="hidden" name="day" value="${day}">

        <div class="form-group">
            <label for="time">Время приема:</label>
            <input type="time" id="time" name="time" required>
        </div>

        <div class="form-group">
            <label for="fullName">ФИО пациента:</label>
            <input type="text" id="fullName" name="fullName" required>
        </div>

        <div class="form-group">
            <label for="birthDate">Дата рождения:</label>
            <input type="text" id="birthDate" name="birthDate" placeholder="ГГГГ-ММ-ДД" required>
        </div>

        <div class="form-group">
            <label for="type">Тип приема:</label>
            <select id="type" name="type" required>
                <#list types as t>
                    <option value="${t.name()}">${t.title}</option>
                </#list>
            </select>
        </div>

        <div class="form-group">
            <label for="symptoms">Симптомы / Жалобы:</label>
            <textarea id="symptoms" name="symptoms" required></textarea>
        </div>

        <button type="submit" class="btn-submit">Записать пациента</button>
    </form>
</div>

</body>
</html>
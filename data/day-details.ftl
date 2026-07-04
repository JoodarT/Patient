<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Записи на ${day} июля</title>
    <style>
        * { box-sizing: border-box; }
        body { font-family: Arial, sans-serif; background-color: #f4f6f9; margin: 0; padding: 20px; }
        .container { max-width: 1000px; margin: 0 auto; background: #fff; padding: 20px; border-radius: 8px; box-shadow: 0 2px 5px rgba(0,0,0,0.1); }
        h1 { color: #333; }
        .actions { margin-top: 20px; display: flex; justify-content: space-between; align-items: center; }
        table { width: 100%; border-collapse: collapse; margin-top: 20px; }
        th, td { padding: 12px; text-align: left; border-bottom: 1px solid #ddd; }
        th { background-color: #f8f9fa; font-weight: bold; }
        .badge { padding: 4px 8px; border-radius: 4px; font-size: 12px; font-weight: bold; }
        .primary { background-color: #e3f2fd; color: #0d47a1; }
        .secondary { background-color: #e8f5e9; color: #1b5e20; }
        .back-link { color: #1e88e5; text-decoration: none; }
        .back-link:hover { text-decoration: underline; }
        .btn-add { background-color: #4caf50; color: white; padding: 10px 15px; border: none; border-radius: 4px; text-decoration: none; font-size: 14px; }
        .btn-add:hover { background-color: #43a047; }
        .btn-delete { background-color: #f44336; color: white; padding: 6px 12px; border: none; border-radius: 4px; cursor: pointer; font-size: 12px; }
        .btn-delete:hover { background-color: #d32f2f; }
    </style>
</head>
<body>

<div class="container">
    <h1>Список пациентов на ${day} июля 2026 года</h1>

    <div class="actions">
        <a href="/calendar" class="back-link">&larr; Вернуться к календарю</a>
        <a href="/book?date=${day}" class="btn-add">Записать нового пациента</a>
    </div>

    <#if patients?size == 0>
        <p style="margin-top: 20px; color: #666;">На этот день записей нет.</p>
    <#else>
        <table>
            <thead>
                <tr>
                    <th>Время</th>
                    <th>ФИО пациента</th>
                    <th>Дата рождения</th>
                    <th>Тип приема</th>
                    <th>Симптомы (Анамнез)</th>
                    <th>Действие</th>
                </tr>
            </thead>
            <tbody>
                <#list patients as p>
                    <tr>
                        <td><strong>${p.time}</strong></td>
                        <td>${p.fullName}</td>
                        <td>${p.birthDate}</td>
                        <td>
                            <span class="badge ${p.type.name()?lower_case}">
                                ${p.type.title}
                            </span>
                        </td>
                        <td>${p.symptoms}</td>
                        <td>
                            <form action="/delete" method="POST" style="margin: 0;">
                                <input type="hidden" name="id" value="${p.id}">
                                <input type="hidden" name="day" value="${day}">
                                <button type="submit" class="btn-delete">Удалить</button>
                            </form>
                        </td>
                        <td>
                            <div style="display: flex; gap: 5px;">
                                <a href="/move?id=${p.id}" style="background-color: #2196f3; color: white; padding: 6px 12px; border-radius: 4px; text-decoration: none; font-size: 12px;">Перенести</a>


                            </div>
                        </td>
                    </tr>
                </#list>
            </tbody>
        </table>
    </#if>
</div>

</body>
</html>
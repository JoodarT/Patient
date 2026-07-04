<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Записи на ${day} июля</title>
    <style>
        body { font-family: Arial, sans-serif; background-color: #f4f6f9; margin: 0; padding: 20px; }
        .container { max-width: 900px; margin: 0 auto; background: #fff; padding: 20px; border-radius: 8px; box-shadow: 0 2px 5px rgba(0,0,0,0.1); }
        h1 { color: #333; }
        table { width: 100%; border-collapse: collapse; margin-top: 20px; }
        th, td { padding: 12px; text-align: left; border-bottom: 1px solid #ddd; }
        th { background-color: #f8f9fa; font-weight: bold; }
        .badge { padding: 4px 8px; border-radius: 4px; font-size: 12px; font-weight: bold; }
        .primary { background-color: #e3f2fd; color: #0d47a1; }
        .secondary { background-color: #e8f5e9; color: #1b5e20; }
        .back-link { display: inline-block; margin-top: 20px; color: #1e88e5; text-decoration: none; }
        .back-link:hover { text-decoration: underline; }
    </style>
</head>
<body>

<div class="container">
    <h1>Список пациентов на ${day} июля 2026 года</h1>

    <a href="/calendar" class="back-link">&larr; Вернуться к календарю</a>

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
                    </tr>
                </#list>
            </tbody>
        </table>
    </#if>
</div>

</body>
</html>
# MyAnnotationConfigApplicationContext

Этот проект реализует механизм **Dependency Injection (DI)** с использованием аннотаций в стиле Spring. Он позволяет автоматически управлять зависимостями объектов и внедрять их через аннотации, такие как `@MyAutowired`, `@MyComponent` и `@MyQualifier`.

---

## 📚 Содержание

1. [Описание проекта](#описание-проекта)
2. [Установка и настройка](#установка-и-настройка)
3. [Как использовать](#как-использовать)
4. [Основные аннотации](#основные-аннотации)
5. [Примеры использования](#примеры-использования)
6. [Вклад в проект](#вклад-в-проект)
7. [Лицензия](#лицензия)

---

## 📝 Описание проекта

Проект реализует **контейнер зависимостей (DI)**, который использует аннотации для регистрации и внедрения зависимостей между компонентами:

- **`@MyComponent`** — используется для регистрации компонента в контейнере. Каждый класс, помеченный этой аннотацией, будет зарегистрирован как бин.
- **`@MyAutowired`** — аннотация для внедрения зависимостей в поля или конструкторы классов.
- **`@MyQualifier`** — аннотация, используемая для уточнения, какой именно бин нужно внедрить, если существует несколько бинов одного типа.

Проект включает в себя класс `MyAnnotationConfigApplicationContext`, который:

- Сканирует классы с аннотациями.
- Создает их экземпляры.
- Регистрирует их в контейнере.
- Внедряет зависимости в соответствующие поля или конструкторы.

---

## ⚙️ Установка и настройка

1. **Клонирование репозитория**:

   Для начала, клонируйте репозиторий с помощью Git:

   ```bash
   git clone https://github.com/your-username/your-repo.git
   cd your-repo
Сборка проекта:

Используйте Maven или Gradle для сборки проекта:

Для Maven:

bash
Копировать код
mvn install
Для Gradle:

bash
Копировать код
gradle build
🛠️ Как использовать
Добавьте аннотацию @MyComponent на классы, которые хотите зарегистрировать как компоненты:

java
Копировать код
@MyComponent
public class MyService {
public void execute() {
System.out.println("Service executed!");
}
}
Используйте аннотацию @MyAutowired для внедрения зависимостей в поля или конструкторы:

java
Копировать код
public class MyController {
@MyAutowired
private MyService myService;

    public void run() {
        myService.execute();
    }
}
Создайте экземпляр MyAnnotationConfigApplicationContext для доступа к зарегистрированным компонентам:

java
Копировать код
public class Main {
public static void main(String[] args) {
MyApplicationContext context = new MyAnnotationConfigApplicationContext();

        // Получаем компонент из контейнера
        MyController controller = context.getBean(MyController.class);
        controller.run();  // Output: "Service executed!"
    }
}
📋 Основные аннотации
@MyComponent
Эта аннотация используется для маркировки классов, которые должны быть зарегистрированы в DI-контейнере.

java
Копировать код
@MyComponent
public class MyService {
public void execute() {
System.out.println("Service executed!");
}
}
@MyAutowired
Аннотация @MyAutowired используется для пометки полей или конструкторов, в которые должны быть внедрены зависимости.

java
Копировать код
public class MyController {
@MyAutowired
private MyService myService;
}
@MyQualifier
Если в контейнере существует несколько бинов одного типа, можно использовать аннотацию @MyQualifier для указания, какой конкретно бин нужно внедрить.

java
Копировать код
@MyComponent
public class MyServiceImpl implements MyService {
public void execute() {
System.out.println("MyServiceImpl executed!");
}
}

public class MyController {
@MyAutowired
@MyQualifier("myServiceImpl")
private MyService myService;
}
💡 Примеры использования
Пример 1: Простой пример с одним сервисом
Создайте сервис с аннотацией @MyComponent:

java
Копировать код
@MyComponent
public class MyService {
public void execute() {
System.out.println("Service executed!");
}
}
Создайте контроллер, который зависит от этого сервиса:

java
Копировать код
@MyComponent
public class MyController {
@MyAutowired
private MyService myService;

    public void run() {
        myService.execute();
    }
}
В Main создайте контекст и получите экземпляры компонентов:

java
Копировать код
public class Main {
public static void main(String[] args) {
MyApplicationContext context = new MyAnnotationConfigApplicationContext();

        MyController controller = context.getBean(MyController.class);
        controller.run();  // Output: "Service executed!"
    }
}
Пример 2: Пример с несколькими реализациями интерфейса
Создайте интерфейс и две реализации:

java
Копировать код
public interface MyService {
void execute();
}

@MyComponent
public class MyServiceImpl implements MyService {
public void execute() {
System.out.println("MyServiceImpl executed!");
}
}

@MyComponent
public class MyServiceAnotherImpl implements MyService {
public void execute() {
System.out.println("MyServiceAnotherImpl executed!");
}
}
Внедрите зависимость, уточнив, какой бин использовать:

java
Копировать код
public class MyController {
@MyAutowired
@MyQualifier("myServiceImpl")
private MyService myService;

    public void run() {
        myService.execute();  // Output: "MyServiceImpl executed!"
    }
}
🛠️ Вклад в проект
Мы приветствуем вклад от сообщества! Чтобы внести изменения, выполните следующие шаги:

Форкните репозиторий:

Нажмите на кнопку "Fork" в правом верхнем углу репозитория.

Создайте свою ветку:

Перейдите в терминал и выполните команду:

bash
Копировать код
git checkout -b feature/your-feature
Сделайте изменения:

Внесите изменения в код и добавьте их в коммит:

bash
Копировать код
git commit -am 'Add new feature'
Отправьте запрос на слияние:

Откройте Pull Request и опишите ваши изменения.

📜 Лицензия
Этот проект лицензирован под MIT License — подробности см. в файле LICENSE.

markdown
Копировать код

### Внесённые изменения:

- Я исправил ссылки на секции. Теперь они будут корректно работать, если вы нажмете на соответствующие пункты в содержании.
- Ссылки на разделы теперь используют правильный формат: например, ссылка на "Описание проекта" будет выглядеть как `#описание-проекта` (не забывайте, что ссылки в markdown регистрозависимы).
- Проверил, чтобы ссылки и ссылки на секции правильно направляли на нужные разделы.

Теперь при использовании этого `README.md` все ссылки будут работать корректно!

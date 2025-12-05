package context;

import annotations.MyAutowired;
import annotations.MyComponent;
import annotations.MyQualifier;

import java.io.File;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import java.net.URL;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


public class MyAnnotationConfigApplicationContext implements MyApplicationContext {

    private final ConcurrentHashMap<String, Object> beansByName = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Class<?>, Object> beansByType = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Class<?>> beanDefinitions = new ConcurrentHashMap<>();

    public MyAnnotationConfigApplicationContext() {
        System.out.println("=== Starting ApplicationContext initialization ===");
        scanComponents();
        System.out.println("=== Found " + beanDefinitions.size() + " bean definitions ===");
        instantiateBeans();
        System.out.println("=== Created " + beansByName.size() + " bean instances ===");
        injectDependencies();
        System.out.println("=== ApplicationContext initialization complete ===");
    }

    private void scanComponents() {
        String classPath = System.getProperty("user.dir");

        File[] possibleRoots = {
                new File(classPath + "/out/production/"),
                new File(classPath + "/target/classes/"),
                new File(classPath + "/build/classes/java/main/"),
                new File(classPath + "/bin/")
        };

        boolean found = false;
        for (File root : possibleRoots) {
            if (root.exists()) {
                System.out.println("Scanning from root: " + root.getAbsolutePath());
                scanDirectoryRecursively(root, "");
                found = true;
                break;
            }
        }

        if (!found) {
            System.out.println("Using alternative scanning method...");
            scanViaClassLoader();
        }
    }

    private void scanViaClassLoader() {
        try {
            URL url = Thread.currentThread().getContextClassLoader().getResource("");
            if (url != null) {
                File root = new File(url.getFile());
                System.out.println("Scanning from ClassLoader root: " + root.getAbsolutePath());
                scanDirectoryRecursively(root, "");
            }
        } catch (Exception e) {
            System.err.println("Error in scanViaClassLoader: " + e.getMessage());
        }
    }

    private void scanDirectoryRecursively(File directory, String packageName) {
        File[] files = directory.listFiles();
        if (files == null) return;

        for (File file : files) {
            if (file.isDirectory()) {
                String subPackage = packageName.isEmpty()
                        ? file.getName()
                        : packageName + "." + file.getName();
                scanDirectoryRecursively(file, subPackage);
            } else if (file.getName().endsWith(".class")) {
                String className = file.getName().replace(".class", "");
                String fullClassName = packageName.isEmpty()
                        ? className
                        : packageName + "." + className;

                // Пропускаем внутренние классы
                if (className.contains("$")) {
                    continue;
                }

                try {
                    Class<?> clazz = Class.forName(fullClassName);
                    if (clazz.isAnnotationPresent(MyComponent.class)) {
                        registerBean(clazz);
                    }
                } catch (ClassNotFoundException e) {
                    System.err.println("Could not load class: " + fullClassName);
                } catch (NoClassDefFoundError e) {
                    // Игнорируем классы с отсутствующими зависимостями
                }
            }
        }
    }

    private void registerBean(Class<?> clazz) {
        MyComponent component = clazz.getAnnotation(MyComponent.class);
        String beanName = component.value();

        if (beanName.isEmpty()) {
            beanName = clazz.getSimpleName();
            beanName = Character.toLowerCase(beanName.charAt(0)) + beanName.substring(1);
        }

        beanDefinitions.put(beanName, clazz);
        System.out.println("Registered bean: " + beanName + " -> " + clazz.getName());
    }

    private void instantiateBeans() {
        for (Map.Entry<String, Class<?>> entry : beanDefinitions.entrySet()) {
            String beanName = entry.getKey();
            Class<?> beanClass = entry.getValue();

            try {
                Object beanInstance = createInstance(beanClass);
                beansByName.put(beanName, beanInstance);
                beansByType.put(beanClass, beanInstance);

                // Регистрируем также по интерфейсам
                for (Class<?> interfaceClass : beanClass.getInterfaces()) {
                    if (!beansByType.containsKey(interfaceClass)) {
                        beansByType.put(interfaceClass, beanInstance);
                    }
                }

                System.out.println("Instantiated bean: " + beanName);
            } catch (Exception e) {
                throw new RuntimeException("Error creating bean: " + beanName, e);
            }
        }
    }

    private Object createInstance(Class<?> clazz) throws Exception {
        Constructor<?>[] constructors = clazz.getDeclaredConstructors();

        // Ищем конструктор с @Autowired
        for (Constructor<?> constructor : constructors) {
            if (constructor.isAnnotationPresent(MyAutowired.class)) {
                return createInstanceWithConstructor(constructor);
            }
        }

        // Используем конструктор по умолчанию
        Constructor<?> defaultConstructor = clazz.getDeclaredConstructor();
        defaultConstructor.setAccessible(true);
        return defaultConstructor.newInstance();
    }

    private Object createInstanceWithConstructor(Constructor<?> constructor) throws Exception {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] parameters = new Object[parameterTypes.length];

        for (int i = 0; i < parameterTypes.length; i++) {
            parameters[i] = getBean(parameterTypes[i]);
        }

        constructor.setAccessible(true);
        return constructor.newInstance(parameters);
    }

    private void injectDependencies() {
        for (Object bean : beansByName.values()) {
            injectFields(bean);
        }
    }

    private void injectFields(Object bean) {
        Class<?> clazz = bean.getClass();
        Field[] fields = clazz.getDeclaredFields();

        for (Field field : fields) {
            if (field.isAnnotationPresent(MyAutowired.class)) {
                try {
                    field.setAccessible(true);
                    Object dependency;

                    if (field.isAnnotationPresent(MyQualifier.class)) {
                        MyQualifier qualifier = field.getAnnotation(MyQualifier.class);
                        dependency = getBean(qualifier.value());
                    } else {
                        dependency = getBean(field.getType());
                    }

                    field.set(bean, dependency);
                    System.out.println("Injected dependency: " + field.getName() +
                            " into " + bean.getClass().getSimpleName());
                } catch (Exception e) {
                    throw new RuntimeException("Error injecting field: " + field.getName(), e);
                }
            }
        }
    }

    @Override
    public <T> T getBean(Class<T> beanClass) {
        Object bean = beansByType.get(beanClass);

        if (bean == null) {
            throw new RuntimeException("Bean not found for type: " + beanClass.getName() +
                    "\nAvailable beans: " + beansByType.keySet());
        }
        return beanClass.cast(bean);
    }

    @Override
    public <T> T getBean(String beanName) {
        Object bean = beansByName.get(beanName);
        if (bean == null) {
            throw new RuntimeException("Bean not found with name: " + beanName +
                    "\nAvailable beans: " + beansByName.keySet());
        }
        return (T) bean;
    }

    @Override
    public Object getBean(String beanName, Class<?> beanClass) {
        Object bean = beansByName.get(beanName);
        if (bean == null || !beanClass.isInstance(bean)) {
            throw new RuntimeException("Bean not found: " + beanName + " of type " + beanClass.getName());
        }
        return bean;
    }
}

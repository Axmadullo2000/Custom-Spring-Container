package context;

public interface MyApplicationContext {
    <T> T getBean(Class<T> beanClass);
    <T> T getBean(String beanName);
    Object getBean(String beanName, Class<?> beanClass);
}

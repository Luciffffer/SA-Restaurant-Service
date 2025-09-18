package be.kdg.sa.restaurantservice.domain;

// will be important later

public interface UnitOfWork {
    <T> void registerNew(T entity);
    <T> void registerModified(T entity);
    <T> void registerDeleted(T entity);

    void commit();
    void rollback();
}

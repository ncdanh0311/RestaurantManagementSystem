package com.ccc.repository.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import java.util.List;

public abstract class AbstractStatRepository {

    @PersistenceContext
    protected EntityManager entityManager;

    protected List<Object[]> statsByTimeTemplate(Class<?> entityClass, String dateField, String timeFunc, int year) {
        CriteriaBuilder b = entityManager.getCriteriaBuilder();
        CriteriaQuery<Object[]> q = b.createQuery(Object[].class);
        Root<?> root = q.from(entityClass);

        configureMultiselect(q, b, root, timeFunc, dateField);

        q.where(b.equal(b.function("YEAR", Integer.class, root.get(dateField)), year));
        q.groupBy(b.function(timeFunc, Integer.class, root.get(dateField)));
        q.orderBy(b.asc(b.function(timeFunc, Integer.class, root.get(dateField))));

        return entityManager.createQuery(q).getResultList();
    }

    protected abstract void configureMultiselect(CriteriaQuery<Object[]> q, CriteriaBuilder b, Root<?> root,
            String timeFunc, String dateField);
}

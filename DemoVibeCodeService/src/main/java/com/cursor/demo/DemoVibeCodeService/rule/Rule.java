package com.cursor.demo.DemoVibeCodeService.rule;

/**
 * กติกาแบบเสียบได้สำหรับตรวจสอบ request/response
 */
public interface Rule<T> {
    void validate(T payload) throws RuleViolationException;
}



package io.github.platovd.roomly.controller.core;

import java.util.ArrayList;
import java.util.List;

public final class MiddlewarePipeline {
    private final List<Middleware> middlewares = new ArrayList<>();

    public MiddlewarePipeline use(Middleware middleware) {
        middlewares.add(middleware);
        return this;
    }

    public Handler build(Handler target) {
        Handler chain = target;
        for (int i = middlewares.size() - 1; i >= 0; i--) {
            Middleware current = middlewares.get(i);
            Handler next = chain;
            // handler - функция которая принимает Request и возвращает Response. Как раз за счет этого сюда лепится middleware
            chain = request -> current.apply(request, next);
        }
        return chain;
    }
}


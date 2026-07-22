package com.fx.api.model;

public record AckMessage(long batchId, String status) {}

package com.example.kickoff.model;

import java.math.BigDecimal;

public interface Payable {
    BigDecimal calculateFee();
}

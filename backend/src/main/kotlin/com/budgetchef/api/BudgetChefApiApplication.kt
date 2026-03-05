package com.budgetchef.api

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class BudgetChefApiApplication

fun main(args: Array<String>) {
	runApplication<BudgetChefApiApplication>(*args)
}

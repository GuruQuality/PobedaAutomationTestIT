test:
	mvn test

report:
	mvn allure:report

save-history:
	cp -R target/allure-report/history target/allure-results/ 2>/dev/null || true

serve:
	mvn allure:serve

#новый прогон с сохранением history в тренды после запускаем serve
test-and-report: test report save-history


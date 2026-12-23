# AI usage report

Tool used: ChatGPT.

## How AI was used

- Task 1: Assisted in creating the login STD, including positive, negative and edge cases. The document was reviewed by the candidate.
- Task 2: Generated the Java/Selenium/TestNG test setup and the three required login tests.
- Task 3: Generated two price-sorting tests, the price-order method and its unit tests.
- Task 4: Generated an E2E purchase test with dynamic cheapest-product selection and accurate decimal checks.
- Task 5: Reviewed the supplied OldTest code, identified defects, proposed improvements and helped implement ReviewedTest.java.

## Task 5 — code review

| Issue in OldTest | Impact | Fix in ReviewedTest |
| --- | --- | --- |
| Static WebDriver with no cleanup | Shared state and browser resource leaks | Reuse BaseTest with a fresh driver and quit after every test |
| Absolute XPath for username | Fragile when the page layout changes | Use the element ID via the existing login method |
| Thread.sleep(5000) | Unnecessary delay or unreliable timing | Use WebDriverWait and explicit conditions |
| Product elements collected before sorting | Old ordering or stale element references | Read the displayed price list again after sorting |
| String comparison of prices | Lexicographic order is not numeric order | Parse prices as BigDecimal and compare numeric values |
| Only first and last prices checked | Incorrect order in the middle can be missed | Check the entire list against the expected numeric order |
| Assert.assertTrue(true) and swallowed exceptions | Test can pass despite a defect or execution error | Assert the real result and allow failures to propagate to TestNG |

## AI suggestion not adopted

An alternative suggested by AI was to refactor the entire project into a Page Object Model, with separate classes for each screen. This was not adopted: the exercise is small, BaseTest already provides reusable browser and login functionality, and a larger refactor would add complexity without improving this specific sorting check.

## Verification

The Java source was compiled against the declared Selenium and TestNG versions. All 12 unit test cases passed in TestNG. ReviewedTest was launched in headless mode, but Chrome exited during setup (SessionNotCreatedException). TestNG reported one skipped test and one configuration failure. Browser tests remain unverified; no browser-test pass result is claimed.

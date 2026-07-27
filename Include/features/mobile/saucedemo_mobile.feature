@e2e
Feature: SauceDemo Mobile

  @MobileLoginSuccess @regresion
  Scenario: Validate successful mobile login
    Given mobile app is started
    When mobile user logs in
    Then mobile products screen should be displayed

  @MobileCheckoutSuccess
  Scenario: Validate successful mobile checkout
    #Given mobile app is started
    #When mobile user logs in
    #And mobile user adds product to cart
    #Then mobile cart should contain the selected product

  @MobileLoginLockedUser
  Scenario: Validate locked user mobile login
    Given mobile app is started
    When mobile user logs in with locked user
    Then mobile login error should be displayed
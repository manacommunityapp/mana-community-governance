Feature: Governance microservice meetings, committee, elections, and auth guards

  Background:
    * url baseUrl

  Scenario: Unauthenticated governance requests are blocked and authenticated callers list meetings & committee
    * configure headers = null
    Given path '/api/v1/governance/meetings'
    When method GET
    Then match [401, 403] contains responseStatus

    Given path '/api/v1/governance/meetings'
    And header Authorization = 'Bearer ' + residentToken
    When method GET
    Then status 200

    Given path '/api/v1/governance/committee/active'
    And header Authorization = 'Bearer ' + adminToken
    When method GET
    Then match [200, 404] contains responseStatus

    Given path '/api/v1/governance/elections'
    And header Authorization = 'Bearer ' + residentToken
    When method GET
    Then status 200

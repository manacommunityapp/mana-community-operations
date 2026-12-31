Feature: Operations microservice assets and control-room RBAC

  Background:
    * url baseUrl

  Scenario: Unauthenticated operations calls fail and control-room/assets guard residents
    * configure headers = null
    Given path '/api/ops/control-room/summary'
    When method GET
    Then match [401, 403] contains responseStatus

    Given path '/api/ops/control-room/summary'
    And header Authorization = 'Bearer ' + residentToken
    When method GET
    Then status 403

    Given path '/api/ops/control-room/summary'
    And header Authorization = 'Bearer ' + adminToken
    When method GET
    Then status 200

    Given path '/api/assets'
    And header Authorization = 'Bearer ' + adminToken
    When method GET
    Then status 200

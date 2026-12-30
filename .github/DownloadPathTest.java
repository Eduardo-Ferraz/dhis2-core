package org.hisp.dhis.webapi.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.hisp.dhis.test.webapi.H2ControllerIntegrationTestBase;
import org.hisp.dhis.webapi.mvc.CustomRequestMappingHandlerMapping;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.method.HandlerMethod;

/** Which controller method answers a download path. */
class DownloadPathTest extends H2ControllerIntegrationTestBase {
  @Autowired private CustomRequestMappingHandlerMapping mapping;

  @ParameterizedTest
  @CsvSource({
    "/api/sqlViews/a1234567890/data.csv, getViewCsv",
    "/api/sqlViews/a1234567890/data.xls, getViewXls",
    "/api/sqlViews/a1234567890/data.xml, getViewXml",
    "/api/sqlViews/a1234567890/data.pdf, getViewPdf",
    "/api/visualizations/a1234567890/data.csv, getVisualizationDataCsv",
    "/api/visualizations/a1234567890/data.xls, getVisualizationDataXls",
    "/api/visualizations/a1234567890/data.pdf, getVisualizationDataPdf",
    "/api/reports/a1234567890/data.xls, getReportAsXls"
  })
  void downloadPathReachesItsMethod(String path, String method) throws Exception {
    HandlerMethod handler =
        (HandlerMethod) mapping.getHandler(new MockHttpServletRequest("GET", path)).getHandler();
    assertEquals(method, handler.getMethod().getName());
  }
}

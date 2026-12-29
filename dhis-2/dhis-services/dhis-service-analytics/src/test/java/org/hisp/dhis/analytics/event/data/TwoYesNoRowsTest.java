package org.hisp.dhis.analytics.event.data;

import static org.hisp.dhis.test.TestBase.createDataElement;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.hisp.dhis.analytics.AnalyticsMetaDataKey;
import org.hisp.dhis.analytics.event.EventQueryParams;
import org.hisp.dhis.common.DisplayProperty;
import org.hisp.dhis.common.Grid;
import org.hisp.dhis.common.GridHeader;
import org.hisp.dhis.common.QueryItem;
import org.hisp.dhis.common.ValueType;
import org.hisp.dhis.dataelement.DataElement;
import org.hisp.dhis.period.PeriodDimension;
import org.hisp.dhis.system.grid.ListGrid;
import org.junit.jupiter.api.Test;

class TwoYesNoRowsTest {
  @Test
  void twoYesNoRowsKeepTheirOwnValues() {
    DataElement fever = createDataElement('F');
    fever.setValueType(ValueType.BOOLEAN);
    DataElement cough = createDataElement('C');
    cough.setValueType(ValueType.BOOLEAN);
    EventQueryParams.Builder builder =
        new EventQueryParams.Builder()
            .withPeriods(List.of(PeriodDimension.of("2022")), "yearly")
            .withDisplayProperty(DisplayProperty.NAME);
    Grid grid = new ListGrid();
    for (DataElement item : List.of(fever, cough)) {
      builder.addItem(new QueryItem(item, null, item.getValueType(), null, null));
      grid.addHeader(
          new GridHeader(
              item.getUid(), item.getName(), item.getValueType(), false, true, null, null));
    }
    grid.addHeader(new GridHeader("pe", "Period", ValueType.TEXT, false, true))
        .addHeader(new GridHeader("value"));
    grid.addRow().addValue("1").addValue("0").addValue("2022").addValue(5d);
    grid.addRow().addValue("0").addValue("1").addValue("2022").addValue(7d);
    grid.getMetaData().put(AnalyticsMetaDataKey.ITEMS.getKey(), Map.of());
    EventQueryParams params = builder.build();
    EventAggregateService service =
        spy(new EventAggregateService(null, null, null, null, null, null, null, null, null));
    doReturn(grid).when(service).getAggregatedData(params);

    Grid result =
        service.getAggregatedData(
            params,
            new ArrayList<>(List.of("pe")),
            new ArrayList<>(List.of(fever.getUid(), cough.getUid())));

    System.out.println("ROWS " + result.getRows());
    assertEquals(
        Set.of(List.of("Yes", "No", 5d), List.of("No", "Yes", 7d)), Set.copyOf(result.getRows()));
  }
}

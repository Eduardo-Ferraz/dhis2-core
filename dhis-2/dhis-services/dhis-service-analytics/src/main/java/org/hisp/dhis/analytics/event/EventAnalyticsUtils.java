/*
 * Copyright (c) 2004-2022, University of Oslo
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 * list of conditions and the following disclaimer.
 *
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 * this list of conditions and the following disclaimer in the documentation
 * and/or other materials provided with the distribution.
 *
 * 3. Neither the name of the copyright holder nor the names of its contributors 
 * may be used to endorse or promote products derived from this software without
 * specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON
 * ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package org.hisp.dhis.analytics.event;

import static org.hisp.dhis.common.DimensionConstants.DIMENSION_SEP;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Set;
import javax.annotation.CheckForNull;
import org.hisp.dhis.analytics.EventAnalyticsDimensionalItem;
import org.hisp.dhis.common.Grid;

/**
 * @author Henning Haakonsen
 */
public class EventAnalyticsUtils {
  /**
   * Get all combinations from map. Fill the result into list.
   *
   * @param map the map with all values.
   * @param list the list to add values to.
   */
  private static void getCombinations(
      Map<String, List<EventAnalyticsDimensionalItem>> map,
      List<Map<String, EventAnalyticsDimensionalItem>> list) {
    recurse(map, new LinkedList<>(map.keySet()).listIterator(), new LinkedHashMap<>(), list);
  }

  /**
   * A recursive method which finds all permutations of the elements in map.
   *
   * @param map the map with all values.
   * @param iter iterator with keys.
   * @param curMap the current map.
   * @param list the list to add values to.
   */
  public static void recurse(
      Map<String, List<EventAnalyticsDimensionalItem>> map,
      ListIterator<String> iter,
      Map<String, EventAnalyticsDimensionalItem> curMap,
      List<Map<String, EventAnalyticsDimensionalItem>> list) {
    if (!iter.hasNext()) {
      list.add(new LinkedHashMap<>(curMap));
    } else {
      String key = iter.next();
      List<EventAnalyticsDimensionalItem> set = map.get(key);

      for (EventAnalyticsDimensionalItem value : set) {
        curMap.put(key, value);
        recurse(map, iter, curMap, list);
        curMap.remove(key);
      }

      iter.previous();
    }
  }

  /**
   * Get all permutations for event report dimensions. The keys of each permutation keep the order
   * of the keys of the given map.
   *
   * @param dataOptionMap the map to generate permutations from.
   * @return a list of a map with all permutations.
   */
  public static List<Map<String, EventAnalyticsDimensionalItem>> generateEventDataPermutations(
      Map<String, List<EventAnalyticsDimensionalItem>> dataOptionMap) {
    List<Map<String, EventAnalyticsDimensionalItem>> list = new LinkedList<>();
    getCombinations(dataOptionMap, list);
    return list;
  }

  /**
   * Get event data mapping for values. The key of a value is the sorted list of the identifiers of
   * its row, see {@link #getIdentifier(String, String)}.
   *
   * @param grid the grid to collect data from.
   * @param headers the names of the grid headers to include in the identifiers of their column.
   * @return a map with key and values.
   */
  public static Map<List<String>, Object> getAggregatedEventDataMapping(
      Grid grid, Set<String> headers) {
    Map<List<String>, Object> map = new HashMap<>();

    int metaCols = grid.getWidth() - 1;
    int valueIndex = grid.getWidth() - 1;

    for (List<Object> row : grid.getRows()) {
      List<String> ids = new ArrayList<>();

      for (int index = 0; index < metaCols; index++) {
        Object id = row.get(index);

        if (id != null) {
          String header = grid.getHeaders().get(index).getName();
          ids.add(getIdentifier(headers.contains(header) ? header : null, (String) id));
        }
      }

      Collections.sort(ids);

      map.put(ids, row.get(valueIndex));
    }

    return map;
  }

  /**
   * Returns the identifier of an item in a column of a grid. The same item can be in several
   * columns, e.g. "1" for two data elements of type boolean, so the item alone does not tell which
   * column it belongs to.
   *
   * @param header the name of the grid header of the column, or null if it is not known.
   * @param item the item, e.g. a UID, an option code or a period.
   * @return the identifier.
   */
  public static String getIdentifier(@CheckForNull String header, String item) {
    return header == null ? item : header + DIMENSION_SEP + item;
  }

  /**
   * Adds values.
   *
   * @param identifiers the list of list of identifiers.
   * @param valueMap the value map of the input {@link Grid}, as returned by {@link
   *     #getAggregatedEventDataMapping(Grid, Set)}. It depends only on the input grid, so callers
   *     which invoke this method repeatedly for the same grid must build it once and reuse it.
   * @param outputGrid the output {@link Grid}.
   */
  public static void addValues(
      List<List<String>> identifiers, Map<List<String>, Object> valueMap, Grid outputGrid) {
    boolean hasValues = false;

    for (List<String> idList : identifiers) {
      Collections.sort(idList);

      Object value = valueMap.get(idList);
      hasValues = hasValues || value != null;

      outputGrid.addValue(value);
    }

    if (!hasValues) {
      outputGrid.removeCurrentWriteRow();
    }
  }
}

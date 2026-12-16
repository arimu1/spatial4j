/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.locationtech.spatial4j.io;

import org.locationtech.spatial4j.shape.Shape;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;


public class GeneralGeoJSONTest extends GeneralReadWriteShapeTest {

  protected ShapeReader reader;
  protected ShapeWriter writer;

  protected ShapeWriter writerForTests;

  @Before
  @Override
  public void setUp() {
    super.setUp();
    
    reader = ctx.getFormats().getReader(ShapeIO.GeoJSON);
    writer = ctx.getFormats().getWriter(ShapeIO.GeoJSON);
    writerForTests = writer; //ctx.getFormats().getWriter(ShapeIO.GeoJSON);

    Assert.assertNotNull(reader);
    Assert.assertNotNull(writer);
    Assert.assertNotNull(writerForTests);
  }

  @Override
  protected ShapeReader getShapeReader() {
    return reader;
  }

  @Override
  protected ShapeWriter getShapeWriter() {
    return writer;
  }

  @Override
  protected ShapeWriter getShapeWriterForTests() {
    return writerForTests;
  }

  @Test @Override
  public void testWriteThenReadCircle() throws Exception {
    //don't test shape equality; rounding issue in 'km' conversion
    assertRoundTrip(circle(), false);
  }

  @Test @Override
  public void testWriteThenReadBufferedLine() throws Exception {
    //don't test shape equality; rounding issue in 'km' conversion
    assertRoundTrip(bufferedLine(), false);
  }

  //
  // Below ported from GeoJSONReadWriteTest:
  //

  @Test
  public void testParsePoint() throws Exception {
    Shape v = reader.read(pointText());
    assertTrue(point().equals(v));
  }

  @Test
  public void testEncodePoint() throws Exception {
    assertEquals(pointText(), writer.toString(point()));
  }

  @Test
  public void testParseLineString() throws Exception {
    assertEquals(line(), reader.read(lineText()));
  }

  @Test
  public void testEncodeLineString() throws Exception {
    assertEquals(lineText(), strip(writer.toString(line())));
  }

  @Test
  public void testParsePolygon() throws Exception {
    assertEquals(polygon1(), reader.read(polygonText1()));
    assertEquals(polygon2(), reader.read(polygonText2()));
  }

  @Test
  public void testParsePolygonCoordinatesBeforeType() throws Exception {
    // Issue #227: "coordinates" before "type" (RFC 7946 member order is irrelevant).
    String typeFirst = strip(
        "{'type':'Polygon','coordinates':[[[1,0.01],[1,-0.01],[2,-0.02],[3,-0.01],[3,0.01],[1,0.01]]]}");
    String coordinatesFirst =
        "{\"coordinates\":[[[1,0.01],[1,-0.01],[2,-0.02],[3,-0.01],[3,0.01],[1,0.01]]],\"type\":\"Polygon\"}";
    Shape expected = reader.read(typeFirst);
    assertEquals(expected, reader.read(coordinatesFirst));
  }

  @Test
  public void testCircleDistanceWithCoordinatesFirst() throws Exception {
    ShapeReader geoJSON = new GeoJSONReader(ctx, null);
    assertEquals(geoJSON.read(strip("{'type':'Circle','coordinates':[1,2],'radius':10}")),
        geoJSON.read(strip("{'coordinates':[1,2],'type':'Circle','radius':10}")));
    assertEquals(geoJSON.read(strip("{'type':'Circle','coordinates':[1,2],'radius':10,"
            + "'properties':{'radius_units':'km'}}")),
        geoJSON.read(strip("{'coordinates':[1,2],'radius':10,'type':'Circle',"
            + "'properties':{'radius_units':'km'}}")));
  }

  @Test
  public void testLineBufferWithCoordinatesFirst() throws Exception {
    ShapeReader geoJSON = new GeoJSONReader(ctx, null);
    String coords = "[[1,2],[3,4]]";
    assertEquals(geoJSON.read(strip("{'type':'LineString','coordinates':" + coords
            + ",'buffer':5,'properties':{'buffer_units':'km'}}")),
        geoJSON.read(strip("{'coordinates':" + coords
            + ",'type':'LineString','buffer':5,'properties':{'buffer_units':'km'}}")));
  }

  @Test
  public void testDistancesBeforeCoordinatesAndNestedMetadata() throws Exception {
    ShapeReader geoJSON = new GeoJSONReader(ctx, null);
    Shape circle = geoJSON.read(strip("{'type':'Circle','coordinates':[1,2],'radius':10,"
        + "'properties':{'radius_units':'km'}}"));
    assertEquals(circle, geoJSON.read(strip("{'radius':10,'coordinates':[1,2],'type':'Circle',"
        + "'properties':{'meta':{},'radius_units':'km'}}")));
    assertEquals(circle, geoJSON.read(strip("{'coordinates':[1,2],'type':'Circle','radius':10,"
        + "'properties':{'meta':{},'radius_units':'km'}}")));
    assertEquals(geoJSON.read(strip("{'type':'LineString','coordinates':[[1,2],[3,4]],"
            + "'buffer':5,'buffer_units':'km'}")),
        geoJSON.read(strip("{'properties':{'meta':{},'buffer_units':'km'},'buffer':5,"
            + "'coordinates':[[1,2],[3,4]],'type':'LineString'}")));
  }

  @Test
  public void testCoordinatesFirstInCollectionPreservesSibling() throws Exception {
    ShapeReader geoJSON = new GeoJSONReader(ctx, null);
    String prefix = "{'type':'GeometryCollection','geometries':[";
    String suffix = ",{'type':'Point','coordinates':[3,4]}]}";
    assertEquals(geoJSON.read(strip(prefix + "{'type':'Circle','coordinates':[1,2],'radius':10}" + suffix)),
        geoJSON.read(strip(prefix + "{'coordinates':[1,2],'type':'Circle','radius':10}" + suffix)));
  }

  @Test
  public void testEncodePolygon() throws Exception {
    assertEquals(polygonText1(), writer.toString(polygon1()));
    assertEquals(polygonText2(), writer.toString(polygon2()));
  }

  @Test
  public void testParseMultiPoint() throws Exception {
    assertEquals(multiPoint(), reader.read(multiPointText()));
  }

  @Test
  public void testEncodeMultiPoint() throws Exception {
    assertEquals(multiPointText(), writer.toString(multiPoint()));
  }

  @Test
  public void testParseMultiLineString() throws Exception {
    assertEquals(multiLine(), reader.read(multiLineText()));
  }

  @Test
  public void testEncodeMultiLineString() throws Exception {
    assertEquals(multiLineText(), writer.toString(multiLine()));
  }

  @Test
  public void testParseMultiPolygon() throws Exception {
    assertEquals(multiPolygon(), reader.read(multiPolygonText()));
  }

  @Test
  public void testEncodeMultiPolygon() throws Exception {
    assertEquals(multiPolygonText(), writer.toString(multiPolygon()));
  }

  @Test
  public void testEncodeRectangle() throws Exception {
    assertEquals(rectangleText(), strip(writer.toString(rectangle())));
  }

  @Test
  public void testParseGeometryCollection() throws Exception {
    assertEquals(collection(), reader.read(collectionText()));
  }

  @Test
  public void testEncodeGeometryCollection() throws Exception {
    assertEquals(collectionText(), strip(writer.toString(collection())));
  }

  @Test
  public void testEncodeBufferedLineString() throws Exception {
    assertEquals(bufferedLineText(), strip(writer.toString(bufferedLine())));
  }

}
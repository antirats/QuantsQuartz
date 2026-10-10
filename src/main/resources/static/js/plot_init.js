function plot_init(instrument, thelist){
    // Create root element
    // -------------------------------------------------------------------------------
    // https://www.amcharts.com/docs/v5/getting-started/#Root_element
    var root = am5.Root.new("chartdiv");


    // Set themes
    // -------------------------------------------------------------------------------
    // https://www.amcharts.com/docs/v5/concepts/themes/
    root.setThemes([
      am5themes_Animated.new(root)
    ]);


    // Create a stock chart
    // -------------------------------------------------------------------------------
    // https://www.amcharts.com/docs/v5/charts/stock-chart/#Instantiating_the_chart
    var stockChart = root.container.children.push(am5stock.StockChart.new(root, {
    }));


    // Set global number format
    // -------------------------------------------------------------------------------
    // https://www.amcharts.com/docs/v5/concepts/formatters/formatting-numbers/
    root.numberFormatter.set("numberFormat", "#,###.00");


    // Create a main stock panel (chart)
    // -------------------------------------------------------------------------------
    // https://www.amcharts.com/docs/v5/charts/stock-chart/#Adding_panels
    var mainPanel = stockChart.panels.push(am5stock.StockPanel.new(root, {
      wheelY: "zoomX",
      panX: true,
      panY: true
    }));


    // Create value axis
    // -------------------------------------------------------------------------------
    // https://www.amcharts.com/docs/v5/charts/xy-chart/axes/
    var valueAxis = mainPanel.yAxes.push(am5xy.ValueAxis.new(root, {
      renderer: am5xy.AxisRendererY.new(root, {
        pan: "zoom"
      }),
      extraMin: 0.1, // adds some space for for main series
      tooltip: am5.Tooltip.new(root, {}),
      numberFormat: "#,###.00",
      extraTooltipPrecision: 2
    }));

    var dateAxis = mainPanel.xAxes.push(am5xy.GaplessDateAxis.new(root, {
      baseInterval: {
        timeUnit: "minute",
        count: 15
      },
      renderer: am5xy.AxisRendererX.new(root, {}),
      tooltip: am5.Tooltip.new(root, {})
    }));


    // Add series
    // -------------------------------------------------------------------------------
    // https://www.amcharts.com/docs/v5/charts/xy-chart/series/
    var valueSeries = mainPanel.series.push(am5xy.CandlestickSeries.new(root, {
      name: instrument,
      clustered: false,
      valueXField: "Date",
      valueYField: "Close",
      highValueYField: "High",
      lowValueYField: "Low",
      openValueYField: "Open",
      calculateAggregates: true,
      xAxis: dateAxis,
      yAxis: valueAxis,
      legendValueText: "open: [bold]{openValueY}[/] high: [bold]{highValueY}[/] low: [bold]{lowValueY}[/] close: [bold]{valueY}[/]",
      legendRangeValueText: ""
    }));

    var trendSeries = mainPanel.series.push(am5xy.LineSeries.new(root, {
        name:"indicate",
        minBulletDistance: 10,
        clustered: false,
        valueXField: "Date",
        valueYField: "TRADE",
        xAxis: dateAxis,
        yAxis: valueAxis,
        connect: false,
        legendValueText: "[bold]{valueY.formatNumber('#,###.0a')}[/]"
    }));

    var bulletTemplate = am5.Template.new({
      // This will be default fill for bullets that do not have
      // it set via templateField
      fill: am5.color(0xE6E6E6)
    });

    // Period Selector
    // -------------------------------------------------------------------------------
    // https://www.amcharts.com/docs/v5/charts/stock/toolbar/period-selector/
    var periodSelector = am5stock.PeriodSelector.new(root, {
      stockChart: stockChart
    });

    valueSeries.events.once("datavalidated", function() {
      periodSelector.selectPeriod({ timeUnit: "day", count: 10 });
    });

    // Set main value series
    // -------------------------------------------------------------------------------
    // https://www.amcharts.com/docs/v5/charts/stock-chart/#Setting_main_series
    stockChart.set("stockSeries", valueSeries);
    stockChart.set("trendSeries", trendSeries);


    // Add a stock legend
    // -------------------------------------------------------------------------------
    // https://www.amcharts.com/docs/v5/charts/stock-chart/stock-legend/
    var valueLegend = mainPanel.plotContainer.children.push(am5stock.StockLegend.new(root, {
      stockChart: stockChart
    }));


    // Create volume axis
    // -------------------------------------------------------------------------------
    // https://www.amcharts.com/docs/v5/charts/xy-chart/axes/
    var volumeAxisRenderer = am5xy.AxisRendererY.new(root, {
      inside: true
    });

    volumeAxisRenderer.labels.template.set("forceHidden", true);
    volumeAxisRenderer.grid.template.set("forceHidden", true);

    var volumeValueAxis = mainPanel.yAxes.push(am5xy.ValueAxis.new(root, {
      numberFormat: "#.#a",
      height: am5.percent(30),
      y: am5.percent(100),
      centerY: am5.percent(100),
      renderer: volumeAxisRenderer
    }));

    // Add series
    // https://www.amcharts.com/docs/v5/charts/xy-chart/series/
    var volumeSeries = mainPanel.series.push(am5xy.ColumnSeries.new(root, {
          name: "Volume",
          clustered: false,
          valueXField: "Date",
          valueYField: "VWA",
          xAxis: dateAxis,
          yAxis: volumeValueAxis,
          legendValueText: "[bold]{valueY.formatNumber('#,###.0a')}[/]"
        }));

    var MACDSeries = mainPanel.series.push(am5xy.ColumnSeries.new(root, {
      name: "MACD",
      clustered: false,
      valueXField: "Date",
      valueYField: "MACD",
      xAxis: dateAxis,
      yAxis: volumeValueAxis,
      legendValueText: "[bold]{valueY.formatNumber('#,###.0a')}[/]"
    }));

    /**var EMASeries = mainPanel.series.push(am5xy.ColumnSeries.new(root, {
      name: "EMA",
      clustered: false,
      valueXField: "Date",
      valueYField: "EMA",
      xAxis: dateAxis,
      yAxis: volumeValueAxis,
      legendValueText: "[bold]{valueY.formatNumber('#,###.0a')}[/]"
    }));**/

    var EMASeries = mainPanel.series.push(am5xy.LineSeries.new(root, {
          name: "EMA",
          valueXField: "Date",
          valueYField: "EMA",
          xAxis: dateAxis,
          yAxis: volumeValueAxis,
          legendValueText: "[bold]{valueY.formatNumber('#,###.0a')}[/]"
        }));

    var TRIXSeries = mainPanel.series.push(am5xy.ColumnSeries.new(root, {
      name: "TRIX",
      clustered: false,
      valueXField: "Date",
      valueYField: "TRIX",
      xAxis: dateAxis,
      yAxis: volumeValueAxis,
      legendValueText: "[bold]{valueY.formatNumber('#,###.0a')}[/]"
    }));

    var SLOPESeries = mainPanel.series.push(am5xy.ColumnSeries.new(root, {
        name: "SLOPE",
        clustered: false,
        valueXField: "Date",
        valueYField: "SLOPE",
        xAxis: dateAxis,
        yAxis: volumeValueAxis,
        legendValueText: "[bold]{valueY.formatNumber('#,###.0a')}[/]"
    }));


    volumeSeries.columns.template.setAll({
      strokeOpacity: 0,
      fillOpacity: 1.0
    });

    MACDSeries.columns.template.setAll({
      strokeOpacity: 0,
      fillOpacity: 0.8
    });

    SLOPESeries.columns.template.setAll({
      strokeOpacity: 0,
      fillOpacity: 0.4
    });

    TRIXSeries.columns.template.setAll({
      strokeOpacity: 0,
      fillOpacity: 0.4
    });

        // color columns by stock rules
    /** volumeSeries.columns.template.adapters.add("fill", function(fill, target) {
          var dataItem = target.dataItem;
          if (dataItem) {
            return stockChart.getVolumeColor(dataItem);
          }
          return fill;
     });**/

      volumeSeries.columns.template.states.create("riseFromPrevious", {
         fill: am5.color(0x3fff00),
         stroke: am5.color(0x3fff00)
      });

      volumeSeries.columns.template.states.create("dropFromPrevious", {
         fill: am5.color(0xff4f00),
         stroke: am5.color(0xff4f00)
      });

     MACDSeries.columns.template.states.create("riseFromPrevious", {
        fill: am5.color(0xf7cac9),
        stroke: am5.color(0xf7cac9)
     });

     MACDSeries.columns.template.states.create("dropFromPrevious", {
        fill: am5.color(0x92a8d1),
        stroke: am5.color(0x92a8d1)
     });

    SLOPESeries.columns.template.states.create("riseFromPrevious", {
        fill: am5.color(0xffff00),
        stroke: am5.color(0xffff00)
     });

    SLOPESeries.columns.template.states.create("dropFromPrevious", {
        fill: am5.color(0x0000FF),
        stroke: am5.color(0x0000FF)
     });

     TRIXSeries.columns.template.states.create("riseFromPrevious", {
        fill: am5.color(0xf88e36),
        stroke: am5.color(0xf88e36)
     });

     TRIXSeries.columns.template.states.create("dropFromPrevious", {
        fill: am5.color(0x7f2908),
        stroke: am5.color(0x7f2908)
     });

    //TRIXSeries.columns.template.adapters.add("fill", function(fill, target) {
    //  var dataItem = target.dataItem;
    //  if (dataItem) {
    //    return stockChart.getVolumeColor(dataItem);
    //  }
    //  return fill;
    //})


    // Set main series
    // -------------------------------------------------------------------------------
    // https://www.amcharts.com/docs/v5/charts/stock-chart/#Setting_main_series
    stockChart.set("MACDSeries", MACDSeries);
    valueLegend.data.setAll([valueSeries, volumeSeries, MACDSeries, EMASeries, TRIXSeries, SLOPESeries]);


    // Add cursor(s)
    // -------------------------------------------------------------------------------
    // https://www.amcharts.com/docs/v5/charts/xy-chart/cursor/
    mainPanel.set("cursor", am5xy.XYCursor.new(root, {
      yAxis: valueAxis,
      xAxis: dateAxis,
      snapToSeries: [valueSeries],
      snapToSeriesBy: "y!"
    }));


    // Add scrollbar
    // -------------------------------------------------------------------------------
    // https://www.amcharts.com/docs/v5/charts/xy-chart/scrollbars/
    var scrollbar = mainPanel.set("scrollbarX", am5xy.XYChartScrollbar.new(root, {
      orientation: "horizontal",
      height: 50
    }));
    stockChart.toolsContainer.children.push(scrollbar);

    var sbDateAxis = scrollbar.chart.xAxes.push(am5xy.GaplessDateAxis.new(root, {
      baseInterval: {
        timeUnit: "minute",
        count: 15
      },
      renderer: am5xy.AxisRendererX.new(root, {})
    }));

    var sbValueAxis = scrollbar.chart.yAxes.push(am5xy.ValueAxis.new(root, {
      renderer: am5xy.AxisRendererY.new(root, {})
    }));

    var sbSeries = scrollbar.chart.series.push(am5xy.LineSeries.new(root, {
      valueYField: "Close",
      valueXField: "Date",
      xAxis: sbDateAxis,
      yAxis: sbValueAxis
    }));

    sbSeries.fills.template.setAll({
      visible: true,
      fillOpacity: 0.3
    });

    // Set up series type switcher
    // -------------------------------------------------------------------------------
    // https://www.amcharts.com/docs/v5/charts/stock/toolbar/series-type-control/
    var seriesSwitcher = am5stock.SeriesTypeControl.new(root, {
      stockChart: stockChart
    });

    seriesSwitcher.events.on("selected", function(ev) {
      setSeriesType(ev.item.id);
    });

    function getNewSettings(series) {
      var newSettings = [];
      am5.array.each(["name", "valueYField", "highValueYField", "lowValueYField", "openValueYField", "calculateAggregates", "valueXField", "xAxis", "yAxis", "legendValueText", "stroke", "fill"], function(setting) {
        newSettings[setting] = series.get(setting);
      });
      return newSettings;
    }

    function setSeriesType(seriesType) {
      // Get current series and its settings
      var currentSeries = stockChart.get("stockSeries");
      var newSettings = getNewSettings(currentSeries);

      // Remove previous series
      var data = currentSeries.data.values;
      mainPanel.series.removeValue(currentSeries);

      // Create new series
      var series;
      switch (seriesType) {
        case "line":
          series = mainPanel.series.push(am5xy.LineSeries.new(root, newSettings));
          break;
        case "candlestick":
        case "procandlestick":
          newSettings.clustered = false;
          series = mainPanel.series.push(am5xy.CandlestickSeries.new(root, newSettings));
          if (seriesType == "procandlestick") {
            series.columns.template.get("themeTags").push("pro");
          }
          break;
        case "ohlc":
          newSettings.clustered = false;
          series = mainPanel.series.push(am5xy.OHLCSeries.new(root, newSettings));
          break;
      }

      // Set new series as stockSeries
      if (series) {
        valueLegend.data.removeValue(currentSeries);
        series.data.setAll(data);
        stockChart.set("stockSeries", series);
        var cursor = mainPanel.get("cursor");
        if (cursor) {
          cursor.set("snapToSeries", [series]);
        }
        valueLegend.data.insertIndex(0, series);
      }
    }


    // Stock toolbar
    // -------------------------------------------------------------------------------
    // https://www.amcharts.com/docs/v5/charts/stock/toolbar/
    var toolbar = am5stock.StockToolbar.new(root, {
      container: document.getElementById("chartcontrols"),
      stockChart: stockChart,
      controls: [
        am5stock.IndicatorControl.new(root, {
          stockChart: stockChart,
          legend: valueLegend
        }),
        am5stock.DateRangeSelector.new(root, {
          stockChart: stockChart
        }),
        am5stock.PeriodSelector.new(root, {
          stockChart: stockChart
        }),
        seriesSwitcher,
        am5stock.DrawingControl.new(root, {
          stockChart: stockChart
        }),
        am5stock.ResetControl.new(root, {
          stockChart: stockChart
        }),
        am5stock.SettingsControl.new(root, {
          stockChart: stockChart
        })
      ]
    });

    var data = [];
    var indicate_data = [];
    for(var i in thelist) {
       var item = thelist[i];
       var macd_histogram = theList[i].macd_histogram;
       var ema_histogram = theList[i].ema_histogram;
       var st_d_value = theList[i].stochastic_d_value;
       var trix_histogram = theList[i].trix_histogram;
       var vwa_histogram  = theList[i].momentum_histogram;
       var indicate_price = theList[i].indicate_price;
       var indicate_position = theList[i].indicate_position;
       var indicate_action = theList[i].indicate_action;
       var slope_value = theList[i].price_slope_histogram;
       console.log("time="+item.time+", momentum="+item.momentum_histogram+", slope="+item.price_slope);
       data.push({
            Date : item.time,
            Open : item.open,
            High : item.high,
            Low : item.low,
            Close : item.close,
            Volume : item.volume,
            MACD:item.macd_histogram,
            EMA:item.ema_histogram,
            STD:item.stochastic_d_value,
            TRIX:item.trix_histogram,
            VWA:item.momentum_histogram,
            TRADE:item.indicate_price,
            SLOPE:item.price_slope_histogram
        });

        if(indicate_price != null){
               if(indicate_position =="long" && indicate_action == "buy"){
                      indicate_data.push({
                          Date: item.time,
                          TRADE: item.indicate_price,
                          bulletSettings: {
                            fill: am5.color(0x3F51B5)
                          },
                          showType:"longbuy"
                      });
               }else if(indicate_position=="long" && indicate_action=="sale"){
                     indicate_data.push({
                         Date: item.time,
                         TRADE: item.indicate_price,
                         bulletSettings: {
                           fill: am5.color(0x3F51B5),
                           stroke: am5.color(0xFFEA00),
                           strokeWidth: 5
                         },
                         showType:"longsale"
                     });
               }else if(indicate_position=="short" && indicate_action == "sale"){
                     indicate_data.push({
                         Date: item.time,
                         TRADE: item.indicate_price,
                         bulletSettings: {
                           fill: am5.color(0xEF5350)
                         },
                         showType:"shortsale"
                     });
               }else if(indicate_position == "short" && indicate_action =="buy"){
                     indicate_data.push({
                         Date: item.time,
                         TRADE: item.indicate_price,
                         bulletSettings: {
                           fill: am5.color(0xEF5350),
                           stroke: am5.color(0xFFEA00),
                           strokeWidth: 5
                         },
                         showType:"shortbuy"
                     });
               }
        }




    }

    /**trendSeries.bullets.push(function() {
      return am5.Bullet.new(root, {
        sprite: am5.Circle.new(root, {
          radius: 10,
          templateField: "bulletSettings"
        }, bulletTemplate)
      });
    });**/

    trendSeries.bullets.push(function(root, series, dataItem) {
      if (dataItem.dataContext.showType == "longbuy") {
        return am5.Bullet.new(root, {
          sprite: am5.Circle.new(root, {
            radius: 10,
            templateField: "bulletSettings"
            }, bulletTemplate)
        });
      }else if(dataItem.dataContext.showType == "longsale"){
          return am5.Bullet.new(root, {
            sprite: am5.Circle.new(root, {
              radius: 10,
              templateField: "bulletSettings"
              }, bulletTemplate)
          });
      }else if(dataItem.dataContext.showType == "shortsale"){
          return am5.Bullet.new(root, {
            sprite: am5.Triangle.new(root, {
              width:20,
              height: 20,
              centerX: 0,
              centerY: 0,
              templateField: "bulletSettings"
              }, bulletTemplate)
          });
      }else if(dataItem.dataContext.showType == "shortbuy"){
          return am5.Bullet.new(root, {
            sprite: am5.Triangle.new(root, {
              width: 20,
              height: 20,
              centerX: 0,
              centerY: 0,
              templateField: "bulletSettings"
              }, bulletTemplate)
          });
      }
    });


    //console.log("data="+JSON.stringify(data));
    // set data to all series
    valueSeries.data.setAll(data);
    MACDSeries.data.setAll(data);
    EMASeries.data.setAll(data);
    TRIXSeries.data.setAll(data);
    volumeSeries.data.setAll(data);
    trendSeries.data.setAll(indicate_data);
    sbSeries.data.setAll(data);
    SLOPESeries.data.setAll(data);

    stockChart.appear(500)

}

